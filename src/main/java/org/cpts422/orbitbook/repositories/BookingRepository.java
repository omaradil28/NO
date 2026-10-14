package org.cpts422.orbitbook.repositories;

import org.cpts422.orbitbook.entities.Booking;
import org.cpts422.orbitbook.entities.Launch;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface BookingRepository extends CrudRepository<Booking, Long> {

    List<Booking> findByLaunch(Launch launch);

    List<Booking> findByCustomerName(String customerName);

    int countByCustomerNameAndStatus(String customerName, String status);
}
