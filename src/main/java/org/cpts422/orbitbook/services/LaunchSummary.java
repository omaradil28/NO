package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;

/** A launch plus how much of its mass capacity is used (for the launch list). */
public class LaunchSummary {

    private final Launch launch;
    private final double massUsedKg;
    private final double remainingKg;

    public LaunchSummary(Launch launch, double massUsedKg, double remainingKg) {
        this.launch = launch;
        this.massUsedKg = massUsedKg;
        this.remainingKg = remainingKg;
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
}
