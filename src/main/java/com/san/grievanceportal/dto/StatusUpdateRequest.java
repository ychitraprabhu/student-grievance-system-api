package com.san.grievanceportal.dto;

import com.san.grievanceportal.model.GrievanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusUpdateRequest {
    @NotNull(message = "newStatus is required")
    private GrievanceStatus newStatus;
}