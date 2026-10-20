package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;

import java.util.List;

public interface LaunchService {

    Iterable<Launch> findAll();

    Launch save(Launch launch);

    /** UC-03: launches with remaining capacity. Requires a logged-in user. */
    List<LaunchSummary> browseLaunches(Long userId);
}
