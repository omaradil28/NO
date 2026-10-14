package org.cpts422.orbitbook.setup;

import org.cpts422.orbitbook.services.ComplianceReviewService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ComplianceReviewScheduler {

    private final ComplianceReviewService complianceReviewService;

    public ComplianceReviewScheduler(ComplianceReviewService complianceReviewService) {
        this.complianceReviewService = complianceReviewService;
    }

    @Scheduled(fixedRate = 60_000)
    public void releaseExpiredReviews() {
        complianceReviewService.releaseExpiredReviews(LocalDateTime.now());
    }
}
