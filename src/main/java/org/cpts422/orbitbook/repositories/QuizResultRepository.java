package org.cpts422.orbitbook.repositories;

import org.cpts422.orbitbook.entities.QuizResult;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface QuizResultRepository extends CrudRepository<QuizResult, Long> {

    /** A perfect result whose discount has not been spent yet. */
    Optional<QuizResult> findFirstByUserIdAndPerfectTrueAndDiscountUsedFalse(Long userId);

    /** True once the account has spent its one-time discount. */
    boolean existsByUserIdAndDiscountUsedTrue(Long userId);
}
