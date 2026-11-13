package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;

import java.util.List;

/** Everything the manifest page shows for one launch. */
public class ManifestView {

    private final Launch launch;
    private final double massUsedKg;
    private final double remainingKg;
    private final List<Booking> activeBookings;

    public ManifestView(Launch launch, double massUsedKg, double remainingKg,
                        List<Booking> activeBookings) {
        this.launch = launch;
        this.massUsedKg = massUsedKg;
        this.remainingKg = remainingKg;
        this.activeBookings = activeBookings;
    }

    public Launch getLaunch() {
        return launch;
    }

    public double getMassUsedKg() {
        return massUsedKg;
    }

    public double getRemainingKg() {
        return remainingKg;
    }

    public List<Booking> getActiveBookings() {
        return activeBookings;
    }

}
