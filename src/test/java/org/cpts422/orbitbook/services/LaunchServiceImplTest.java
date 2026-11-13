package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LaunchServiceImplTest {

    @Mock
    private LaunchRepository launchRepository;

    @Mock
    private CapacityCalculator capacityCalculator;

    @Mock
    private RoleGuard roleGuard;

    @InjectMocks
    private LaunchServiceImpl launchService;

    @Test
    void testFindAll() {
        List<Launch> launches = List.of(new Launch());
        when(launchRepository.findAll()).thenReturn(launches);

        Iterable<Launch> result = launchService.findAll();

        assertEquals(launches, result);
        verify(launchRepository).findAll();
    }

    @Test
    void testSave() {
        Launch launch = new Launch();
        when(launchRepository.save(launch)).thenReturn(launch);

        Launch result = launchService.save(launch);

        assertSame(launch, result);
        verify(launchRepository).save(launch);
    }

    @Test
    void testBrowseLaunches() {
        Long userId = 1L;
        LaunchSummary summary = new LaunchSummary(new Launch(), 100.0, 400.0);
        when(capacityCalculator.summarizeAll()).thenReturn(List.of(summary));

        List<LaunchSummary> result = launchService.browseLaunches(userId);

        assertEquals(1, result.size());
        verify(roleGuard).requireLoggedIn(userId);
        verify(capacityCalculator).summarizeAll();
    }
}