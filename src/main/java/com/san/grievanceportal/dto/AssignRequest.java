package com.san.grievanceportal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AssignRequest {
    @NotNull(message = "coordinatorId is required")
    private Long coordinatorId;
}