package org.cpts422.orbitbook.setup;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.entities.User;
import org.cpts422.orbitbook.entities.UserRole;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.cpts422.orbitbook.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class InitialSetup implements CommandLineRunner {

    private LaunchRepository launchRepository;

    private BookingRepository bookingRepository;

    private UserRepository userRepository;

    public InitialSetup(LaunchRepository launchRepository, BookingRepository bookingRepository,
                        UserRepository userRepository) {
        this.launchRepository = launchRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        User maxar = saveUserIfMissing(
                new User("Maxar", "operator@maxar.example", UserRole.CUSTOMER));
        saveUserIfMissing(new User("Morgan Manager", "manager@orbitbook.example",
                UserRole.LAUNCH_MANIFEST_MANAGER));
        saveUserIfMissing(new User("Casey Compliance", "compliance@orbitbook.example",
                UserRole.COMPLIANCE_OFFICER));

        Launch falcon = launchRepository.save(
                new Launch("Falcon Rideshare 12", today.plusDays(200), 500));
        launchRepository.save(new Launch("Electron Mission 7", today.plusDays(100), 150));

        Launch delayed = new Launch("Transporter 15", today.plusDays(45), 800);
        delayed.setStatus("DELAYED");
        delayed.setDelayDays(21);
        launchRepository.save(delayed);

        Launch scrubbed = new Launch("Vega C Flight 4", today.plusDays(60), 300);
        scrubbed.setStatus("SCRUBBED");
        launchRepository.save(scrubbed);

        // a past launch so "Maxar" has 3 completed launches and gets the BR7 loyalty discount
        Launch pastLaunch = launchRepository.save(new Launch("Falcon Rideshare 9", today.minusDays(120), 500));
        for (int i = 0; i < 3; i++) {
            bookingRepository.save(completedBooking(maxar, pastLaunch, today.minusDays(300)));
        }
        if (bookingRepository.findByComplianceStatus(ComplianceStatus.PENDING).isEmpty()) {
            bookingRepository.save(pendingComplianceBooking(maxar, falcon, today));
        }
    }

    private User saveUserIfMissing(User user) {
        return userRepository.findByEmail(user.getEmail())
                .orElseGet(() -> userRepository.save(user));
    }

    @NonNull
    private Booking completedBooking(User user, Launch launch, LocalDate bookingDate) {
        Booking booking = new Booking();
        booking.setCustomerName(user.getName());
        booking.setUser(user);
        booking.setLaunch(launch);
        booking.setMassKg(20);
        booking.setSizeUnits(1);
        booking.setOrbit("LEO");
        booking.setBookingDate(bookingDate);
        booking.setTotalPrice(200000);
        booking.setDepositAmount(40000);
        booking.setAmountPaid(200000);
        booking.setBalanceDueDate(launch.getLaunchDate().minusDays(90));
        booking.setStatus("COMPLETED");
        return booking;
    }

    @NonNull
    private Booking pendingComplianceBooking(User user, Launch launch, LocalDate bookingDate) {
        Booking booking = new Booking();
        booking.setCustomerName(user.getName());
        booking.setUser(user);
        booking.setLaunch(launch);
        booking.setMassKg(10);
        booking.setSizeUnits(1);
        booking.setOrbit("LEO");
        booking.setBookingDate(bookingDate);
        booking.setTotalPrice(100000);
        booking.setDepositAmount(20000);
        booking.setAmountPaid(20000);
        booking.setBalanceDueDate(launch.getLaunchDate().minusDays(90));
        booking.setStatus("PENDING");
        booking.setInsured(true);
        booking.setExportControlled(true);
        booking.setComplianceStatus(ComplianceStatus.PENDING);
        booking.setComplianceReviewDeadline(LocalDateTime.now().plusDays(7));
        return booking;
    }
}
