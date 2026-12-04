package org.cpts422.orbitbook.system;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@Tag("system")
@DisplayName("UC-04 Browse Launches and Capacity")
class LaunchBrowseSystemTest extends SystemTestBase {

    @Nested
    @DisplayName("Main flow")
    class MainFlow {

        @Test
        @DisplayName("T1: logged-in user sees seeded launches with capacity columns (BR-12, BR-21)")
        void launchTableShowsSeededLaunches() {
            registerAndLogin();
            page.navigate(url("/launches"));

            assertThat(page).hasURL(url("/launches"));
            assertThat(page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Launches"))).isVisible();
            assertThat(page.getByRole(AriaRole.COLUMNHEADER)).hasCount(7);

            assertThat(page.getByRole(AriaRole.COLUMNHEADER)).containsText(new String[]{
                    "Name", "Date", "Status", "Delay (days)", "Max mass (kg)", "Used (kg)", "Remaining (kg)"});

            // Seeded launches are listed by name
            assertThat(page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(FALCON))).isVisible();
            assertThat(page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(ELECTRON))).isVisible();
        }

        @Test
        @DisplayName("T2: each launch row shows one value per capacity column (BR-12)")
        void launchRowHasAllSevenColumns() {
            registerAndLogin();
            page.navigate(url("/launches"));

            Locator falconRow = page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(FALCON));
            assertThat(falconRow.getByRole(AriaRole.CELL)).hasCount(7);
            assertThat(falconRow.getByRole(AriaRole.CELL).nth(4)).containsText("500"); // max mass seeded as 500 kg
        }
    }
}