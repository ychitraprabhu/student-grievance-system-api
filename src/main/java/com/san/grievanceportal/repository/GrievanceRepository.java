package com.san.grievanceportal.repository;

import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrievanceRepository extends JpaRepository<Grievance, Long> {

    List<Grievance> findBySubmittedBy(User submittedBy);
}