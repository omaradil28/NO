package org.cpts422.orbitbook.repositories;

import org.cpts422.orbitbook.entities.Launch;
import org.springframework.data.repository.CrudRepository;

public interface LaunchRepository extends CrudRepository<Launch, Long> {
}
