package org.cpts422.orbitbook.repositories;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.ComplianceStatus;
import org.cpts422.orbitbook.entities.Launch;
import org.cpts422.orbitbook.entities.User;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends CrudRepository<Booking, Long> {

    List<Booking> findByLaunch(Launch launch);

    List<Booking> findByLaunchId(Long launchId);

    List<Booking> findByManifestStatus(String manifestStatus);

    List<Booking> findByCustomerName(String customerName);

    List<Booking> findByUser(User user);

    List<Booking> findByComplianceStatus(ComplianceStatus complianceStatus);

    List<Booking> findByComplianceStatusAndComplianceReviewDeadlineLessThanEqual(
            ComplianceStatus complianceStatus, LocalDateTime deadline);

    int countByCustomerNameAndStatus(String customerName, String status);
}