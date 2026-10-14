package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Service;

@Service
public class LaunchServiceImpl implements LaunchService {

    private LaunchRepository launchRepository;

    public LaunchServiceImpl(LaunchRepository launchRepository) {
        this.launchRepository = launchRepository;
    }

    @Override
    public Iterable<Launch> findAll() {
        return launchRepository.findAll();
    }

    @Override
    public Launch save(Launch launch) {
        return launchRepository.save(launch);
    }
}
