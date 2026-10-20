package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;

/** UC-14: delay or scrub a launch. Requires the manager role (BR-21). */
public interface LaunchStatusService {

    /** Adds delay days and marks the launch DELAYED (BR-24). */
    Launch delayLaunch(Long actorId, Long launchId, int days);

    /** Marks the launch SCRUBBED and refunds every active booking in full (BR-25). */
    Launch scrubLaunch(Long actorId, Long launchId);
}
