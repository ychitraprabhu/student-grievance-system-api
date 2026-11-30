package com.san.grievanceportal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GrievanceRequest {
    @NotBlank(message = "Title cannot be empty!")
    @Size(max = 100, message = "Title must be at most 100 characters")
    private String title;

    @NotBlank(message = "Description cannot be empty!")
    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;
}
