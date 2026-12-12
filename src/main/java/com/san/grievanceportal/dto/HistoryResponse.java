package com.san.grievanceportal.dto;

import com.san.grievanceportal.model.GrievanceStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class HistoryResponse {
    private Long id;
    private GrievanceStatus oldStatus;
    private GrievanceStatus newStatus;
    private String changedBy;
    private LocalDateTime changedAt;
}