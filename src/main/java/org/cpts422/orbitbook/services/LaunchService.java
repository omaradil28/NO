package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;

public interface LaunchService {

    Iterable<Launch> findAll();

    Launch save(Launch launch);
}
