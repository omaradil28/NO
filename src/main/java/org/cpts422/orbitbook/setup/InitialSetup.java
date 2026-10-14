package org.cpts422.orbitbook.setup;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.BookingRepository;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class InitialSetup implements CommandLineRunner {

    private LaunchRepository launchRepository;

    private BookingRepository bookingRepository;

    public InitialSetup(LaunchRepository launchRepository, BookingRepository bookingRepository) {
        this.launchRepository = launchRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();

        launchRepository.save(new Launch("Falcon Rideshare 12", today.plusDays(200), 500));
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
            bookingRepository.save(completedBooking("Maxar", pastLaunch, today.minusDays(300)));
        }
    }

    private Booking completedBooking(String customerName, Launch launch, LocalDate bookingDate) {
        Booking booking = new Booking();
        booking.setCustomerName(customerName);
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
}
