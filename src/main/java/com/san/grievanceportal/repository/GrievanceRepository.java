package com.san.grievanceportal.repository;

import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface GrievanceRepository extends JpaRepository<Grievance, Long> {
    List<Grievance> findBySubmittedBy(User submittedBy);
    List<Grievance> findByStatusInAndUpdatedAtBefore(Collection<GrievanceStatus> statuses, LocalDateTime cutoff);
}