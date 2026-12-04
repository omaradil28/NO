package org.cpts422.orbitbook.system;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.FormData;
import com.microsoft.playwright.options.RequestOptions;
import com.microsoft.playwright.options.SelectOption;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Shared set-up for the Playwright system tests: starts the real application on a random
 * port (in-memory H2, seeded by InitialSetup and ManagerSetup), starts one browser per test
 * class and gives every test a fresh browser context, so no cookies or sessions are shared.
 *
 * Each test class starts with a freshly started application and sample data
 * (@DirtiesContext), so a class that changes a launch cannot break another class.
 * Tests inside one class share that database. To keep them independent, every test creates
 * its own customer with a unique name and only looks at that customer's row, and books
 * small payloads so launch capacity is never the thing that fails.
 */
@Tag("system")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
abstract class SystemTestBase {

    // Column positions in the bookings table (see bookings.html).
    static final int COL_CUSTOMER = 1;
    static final int COL_LAUNCH = 2;
    static final int COL_COMPLIANCE = 7;
    static final int COL_DEADLINE = 8;
    static final int COL_TOTAL = 9;
    static final int COL_PAID = 10;
    static final int COL_BALANCE_DUE = 11;
    static final int COL_STATUS = 12;
    static final int COL_REFUND = 13;

    // Launch names seeded by InitialSetup.
    static final String FALCON = "Falcon Rideshare 12";      // +200 days, 500 kg, on schedule
    static final String ELECTRON = "Electron Mission 7";     // +100 days, 150 kg, on schedule
    static final String DELAYED = "Transporter 15";          // +45 days, 800 kg, delayed 21 days
    static final String SCRUBBED = "Vega C Flight 4";        // scrubbed

    private static final AtomicInteger COUNTER = new AtomicInteger();

    static Playwright playwright;
    static Browser browser;

    @LocalServerPort
    int port;

    BrowserContext context;
    Page page;

    @BeforeAll
    static void launchBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void openNewContext() {
        context = browser.newContext();
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        context.close();
    }

    // ---------- navigation and test data ----------

    String url(String path) {
        return "http://localhost:" + port + path;
    }

    void openBookings() {
        page.navigate(url("/bookings"));
    }

    /** A customer name nobody else uses, so a test can find exactly its own booking row. */
    String uniqueCustomer(String prefix) {
        return prefix + " " + COUNTER.incrementAndGet() + "-" + System.nanoTime() % 1_000_000;
    }

    String uniqueEmail() {
        return "user" + COUNTER.incrementAndGet() + "-" + System.nanoTime() % 1_000_000 + "@example.com";
    }

    // ---------- money helpers ----------

    static String money(double amount) {
        return String.format(Locale.US, "%,.2f", amount);
    }

    static boolean todayIsFriday() {
        return LocalDate.now().getDayOfWeek() == DayOfWeek.FRIDAY;
    }

    /**
     * Applies the discounts a quote shows today to a price. BR-04/05 are the loyalty and quiz
     * discounts, BR-06 is the 2% Friday discount, BR-07 says they are applied one after another,
     * and the total is rounded to cents.
     */
    static double afterDiscounts(double priceBeforeDiscounts, boolean loyalty, boolean quiz) {
        double price = priceBeforeDiscounts;
        if (loyalty) {
            price = price * 0.85;
        }
        if (quiz) {
            price = price * 0.95;
        }
        if (todayIsFriday()) {
            price = price * 0.98;
        }
        return Math.round(price * 100) / 100.0;
    }

    // ---------- booking page helpers ----------

    void fillBookingForm(String customer, String launch, String massKg, int sizeUnits, String orbit) {
        page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Customer name:")).fill(customer);
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Launch:"))
                .selectOption(new SelectOption().setLabel(launch));
        page.getByRole(AriaRole.SPINBUTTON, new Page.GetByRoleOptions().setName("Mass (kg):")).fill(massKg);
        page.getByRole(AriaRole.SPINBUTTON, new Page.GetByRoleOptions().setName("Size (U):"))
                .fill(String.valueOf(sizeUnits));
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("Target orbit:")).selectOption(orbit);
    }

    void requestQuote(String customer, String launch, String massKg, int sizeUnits, String orbit) {
        openBookings();
        fillBookingForm(customer, launch, massKg, sizeUnits, orbit);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Get quote")).click();
    }

    /** Books a 1 kg, 1U, LEO payload on the given launch and waits for the confirmation. */
    void bookSmallPayload(String customer, String launch) {
        book(customer, launch, "1", 1, "LEO");
    }

    void book(String customer, String launch, String massKg, int sizeUnits, String orbit) {
        openBookings();
        fillBookingForm(customer, launch, massKg, sizeUnits, orbit);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Book (pay 20% deposit)")).click();
    }

    /** The table row of one customer's booking. */
    Locator bookingRow(String customer) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(customer));
    }

    static Locator cell(Locator row, int column) {
        return row.getByRole(AriaRole.CELL).nth(column);
    }

    static Locator button(Locator row, String name) {
        return row.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(name));
    }

    /** Books a small payload and checks the row is there, so later steps can use it. */
    Locator bookAndFindRow(String customer, String launch) {
        bookSmallPayload(customer, launch);
        assertThat(page.getByText("Booking created. 20% deposit charged.")).isVisible();
        Locator row = bookingRow(customer);
        assertThat(row).isVisible();
        return row;
    }

    /**
     * Posts a form straight to the server without going through the browser form. The browser
     * blocks some invalid values (mass 0, size 0) before they are sent, but the server must
     * still reject them, so those server-side rules are tested this way. Redirects are not
     * followed, so the one-time flash message is still waiting when the page opens /bookings.
     */
    void postForm(String path, FormData form) {
        APIResponse response = context.request().post(url(path),
                RequestOptions.create().setForm(form).setMaxRedirects(0));
        if (response.status() != 302 && response.status() != 303) {
            throw new AssertionError("Expected a redirect from " + path + " but got " + response.status());
        }
    }

    // ---------- account helpers ----------

    void register(String name, String email, String password) {
        page.navigate(url("/register"));
        page.getByLabel("Name", new Page.GetByLabelOptions().setExact(true)).fill(name);
        page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(email);
        page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true)).fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Register")).click();
    }

    void login(String email, String password) {
        page.navigate(url("/login"));
        page.getByLabel("Email", new Page.GetByLabelOptions().setExact(true)).fill(email);
        page.getByLabel("Password", new Page.GetByLabelOptions().setExact(true)).fill(password);
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Log in")).click();
    }

    /** Registers a new customer account and logs in as that customer. Returns the account's name. */
    String registerAndLogin() {
        String name = uniqueCustomer("Quiz Taker");
        String email = uniqueEmail();
        register(name, email, "Passw0rd1");
        login(email, "Passw0rd1");
        assertThat(page).hasURL(url("/profile"));
        return name;
    }
}
