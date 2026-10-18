package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LaunchServiceImpl implements LaunchService {

    private final LaunchRepository launchRepository;
    private final CapacityCalculator capacityCalculator;
    private final RoleGuard roleGuard;

    public LaunchServiceImpl(LaunchRepository launchRepository,
                             CapacityCalculator capacityCalculator,
                             RoleGuard roleGuard) {
        this.launchRepository = launchRepository;
        this.capacityCalculator = capacityCalculator;
        this.roleGuard = roleGuard;
    }

    @Override
    public Iterable<Launch> findAll() {
        return launchRepository.findAll();
    }

    @Override
    public Launch save(Launch launch) {
        return launchRepository.save(launch);
    }

    @Override
    public List<LaunchSummary> browseLaunches(Long userId) {
        roleGuard.requireLoggedIn(userId);
        return capacityCalculator.summarizeAll();
    }
}
