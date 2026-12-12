package com.san.grievanceportal.scheduler;

import com.san.grievanceportal.dto.StatusUpdateRequest;
import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.repository.GrievanceRepository;
import com.san.grievanceportal.service.GrievanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class EscalationScheduler {

    private static final List<GrievanceStatus> ACTIVE_STATUSES = List.of(
            GrievanceStatus.SUBMITTED,
            GrievanceStatus.UNDER_REVIEW,
            GrievanceStatus.IN_PROGRESS);

    private final GrievanceRepository grievanceRepository;
    private final GrievanceService grievanceService;
    private final long thresholdMinutes;

    public EscalationScheduler(GrievanceRepository grievanceRepository,
                               GrievanceService grievanceService,
                               @Value("${app.escalation.threshold-minutes}") long thresholdMinutes) {
        this.grievanceRepository = grievanceRepository;
        this.grievanceService = grievanceService;
        this.thresholdMinutes = thresholdMinutes;
    }

    @Scheduled(fixedDelayString = "${app.escalation.scan-interval-ms}")
    public void escalateStaleGrievances() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(thresholdMinutes);

        List<Grievance> staleGrievances =
                grievanceRepository.findByStatusInAndUpdatedAtBefore(ACTIVE_STATUSES, cutoff);

        for (Grievance grievance : staleGrievances) {
            GrievanceStatus before = grievance.getStatus();
            try {
                StatusUpdateRequest request = new StatusUpdateRequest();
                request.setNewStatus(GrievanceStatus.ESCALATED);

                // null email = changed by the system, not by a user
                grievanceService.updateStatus(grievance.getId(), request, null);

                log.info("Escalated grievance {} (was {}, last updated {})",
                        grievance.getId(), before, grievance.getUpdatedAt());
            } catch (RuntimeException e) {
                log.error("Failed to escalate grievance {}: {}", grievance.getId(), e.getMessage());
            }
        }
    }
}