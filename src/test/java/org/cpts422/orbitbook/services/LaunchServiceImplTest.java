package org.cpts422.orbitbook.services;

import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.repositories.LaunchRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LaunchServiceImpl (UC-04 Browse Launches and Capacity, BR-12, BR-21)")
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
    @DisplayName("UC-04-TC-001 Returns all launches from repository")
    void findAllReturnsLaunches() {
        List<Launch> launches = List.of(new Launch());
        when(launchRepository.findAll()).thenReturn(launches);

        Iterable<Launch> result = launchService.findAll();

        assertEquals(launches, result);
        verify(launchRepository).findAll();
    }

    @Test
    @DisplayName("UC-04-TC-002 Saves and returns launch entity")
    void savePersistsLaunch() {
        Launch launch = new Launch();
        when(launchRepository.save(launch)).thenReturn(launch);

        Launch result = launchService.save(launch);

        assertSame(launch, result);
        verify(launchRepository).save(launch);
    }

    @Test
    @DisplayName("UC-04-TC-003 Logged-in user receives launch capacity summaries")
    void browseLaunchesReturnsSummariesForAuthenticatedUser() {
        Long userId = 1L;
        LaunchSummary summary = new LaunchSummary(new Launch(), 100.0, 400.0);
        when(capacityCalculator.summarizeAll()).thenReturn(List.of(summary));

        List<LaunchSummary> result = launchService.browseLaunches(userId);

        assertEquals(1, result.size());
        assertSame(summary, result.get(0));
        verify(roleGuard).requireLoggedIn(userId);
        verify(capacityCalculator).summarizeAll();
    }

    @Test
    @DisplayName("UC-04-TC-004 Unauthenticated user is rejected and summaries are not returned")
    void browseLaunchesRejectsUnauthenticatedUser() {
        doThrow(new IllegalStateException("User must be logged in"))
                .when(roleGuard).requireLoggedIn(null);

        assertThrows(IllegalStateException.class, () -> launchService.browseLaunches(null));

        verify(roleGuard).requireLoggedIn(null);
        verifyNoInteractions(capacityCalculator);
    }
}