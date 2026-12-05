package com.san.grievanceportal.service;

import com.san.grievanceportal.dto.GrievanceRequest;
import com.san.grievanceportal.dto.GrievanceResponse;
import com.san.grievanceportal.exception.GrievanceNotFoundException;
import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.repository.GrievanceRepository;
import com.san.grievanceportal.dto.StatusUpdateRequest;
import com.san.grievanceportal.exception.InvalidTransitionException;
import com.san.grievanceportal.repository.UserRepository;
import com.san.grievanceportal.model.User;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GrievanceService {
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;

    public GrievanceService(GrievanceRepository grievanceRepository, UserRepository userRepository) {
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
    }

    public GrievanceResponse createGrievance(GrievanceRequest grievanceRequest, String email) {
        LocalDateTime now = LocalDateTime.now();
        User submitter = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));

        Grievance grievance = new Grievance();
        grievance.setTitle(grievanceRequest.getTitle());
        grievance.setDescription(grievanceRequest.getDescription());
        grievance.setStatus(GrievanceStatus.SUBMITTED);
        grievance.setSubmittedBy(submitter);
        grievance.setCreatedAt(now);
        grievance.setUpdatedAt(now);

        return toResponse(grievanceRepository.save(grievance));
    }

    public List<GrievanceResponse> getAllGrievances() {
        List<GrievanceResponse> grievancesResponse = new ArrayList<>();

        for (Grievance grievance : grievanceRepository.findAll()) {
            grievancesResponse.add(toResponse(grievance));
        }

        return grievancesResponse;
    }

    private GrievanceResponse toResponse(Grievance grievance) {
        GrievanceResponse grievanceResponse = new GrievanceResponse();

        grievanceResponse.setId(grievance.getId());
        grievanceResponse.setTitle(grievance.getTitle());
        grievanceResponse.setDescription(grievance.getDescription());
        grievanceResponse.setStatus(grievance.getStatus());
        grievanceResponse.setCreatedAt(grievance.getCreatedAt());
        grievanceResponse.setUpdatedAt(grievance.getUpdatedAt());

        if (grievance.getSubmittedBy() != null) {
            grievanceResponse.setSubmittedByEmail(grievance.getSubmittedBy().getEmail());
        }
        if (grievance.getAssignedTo() != null) {
            grievanceResponse.setAssignedToEmail(grievance.getAssignedTo().getEmail());
        }

        return grievanceResponse;
    }

    private Grievance findGrievanceOrThrow(Long id) {
        return grievanceRepository.findById(id)
                .orElseThrow(() -> new GrievanceNotFoundException(id));
    }

    public GrievanceResponse getGrievanceById(Long id) {
        return toResponse(findGrievanceOrThrow(id));
    }

    public GrievanceResponse updateGrievance(Long id, GrievanceRequest grievanceRequest) {
        Grievance grievance = findGrievanceOrThrow(id);

        grievance.setTitle(grievanceRequest.getTitle());
        grievance.setDescription(grievanceRequest.getDescription());
        grievance.setUpdatedAt(LocalDateTime.now());

        return toResponse(grievanceRepository.save(grievance));
    }

    public void deleteGrievance(Long id) {
        grievanceRepository.delete(findGrievanceOrThrow(id));
    }

    public GrievanceResponse updateStatus(Long id, StatusUpdateRequest request) {
        Grievance grievance = findGrievanceOrThrow(id);

        GrievanceStatus current = grievance.getStatus();
        GrievanceStatus next = request.getNewStatus();

        if (!current.canTransitionTo(next)) {
            throw new InvalidTransitionException(current, next);
        }

        grievance.setStatus(next);
        grievance.setUpdatedAt(LocalDateTime.now());

        return toResponse(grievanceRepository.save(grievance));
    }

}