package com.san.grievanceportal.repository;

import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrievanceHistoryRepository extends JpaRepository<GrievanceHistory, Long> {

    List<GrievanceHistory> findByGrievanceOrderByIdDesc(Grievance grievance);

    void deleteByGrievance(Grievance grievance);
}