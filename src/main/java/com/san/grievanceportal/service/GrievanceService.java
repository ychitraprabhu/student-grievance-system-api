package com.san.grievanceportal.service;

import com.san.grievanceportal.dto.GrievanceRequest;
import com.san.grievanceportal.dto.GrievanceResponse;
import com.san.grievanceportal.exception.GrievanceNotFoundException;
import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.repository.GrievanceRepository;
import com.san.grievanceportal.dto.StatusUpdateRequest;
import com.san.grievanceportal.exception.InvalidTransitionException;

import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GrievanceService {
    private final GrievanceRepository grievanceRepository;
    public GrievanceService(GrievanceRepository grievanceRepository) {
        this.grievanceRepository = grievanceRepository;
    }

    public GrievanceResponse createGrievance(GrievanceRequest grievanceRequest) {
        Grievance grievance = new Grievance();

        String title = grievanceRequest.getTitle();
        grievance.setTitle(title);

        String description = grievanceRequest.getDescription();
        grievance.setDescription(description);

        GrievanceStatus status = GrievanceStatus.SUBMITTED;
        grievance.setStatus(status);

        LocalDateTime createdAt = LocalDateTime.now();
        grievance.setCreatedAt(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        grievance.setUpdatedAt(updatedAt);

        Grievance savedGrievance = grievanceRepository.save(grievance);

        return toResponse(savedGrievance);
    }

    public List<GrievanceResponse> getAllGrievances() {
        List<Grievance> grievances = grievanceRepository.findAll();
        List<GrievanceResponse> grievancesResponse = new ArrayList<>();

        for (Grievance grievance : grievances) {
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

        return grievanceResponse;
    }

    private Grievance findGrievanceOrThrow(Long id) {
        Grievance grievance = grievanceRepository.findById(id).orElseThrow(()-> new GrievanceNotFoundException(id));
        return grievance;
    }

    public GrievanceResponse getGrievanceById(Long id) {
        return toResponse(findGrievanceOrThrow(id));
    }

    public GrievanceResponse updateGrievance(Long id, GrievanceRequest grievanceRequest) {
        Grievance grievance = findGrievanceOrThrow(id);

        String title = grievanceRequest.getTitle();
        grievance.setTitle(title);

        String description = grievanceRequest.getDescription();
        grievance.setDescription(description);

        LocalDateTime updatedAt = LocalDateTime.now();
        grievance.setUpdatedAt(updatedAt);

        Grievance savedGrievance = grievanceRepository.save(grievance);

        return toResponse(savedGrievance);

    }

    public void deleteGrievance(Long id) {
        Grievance grievance = findGrievanceOrThrow(id);
        grievanceRepository.delete(grievance);
    }

    public GrievanceResponse updateStatus(Long id, StatusUpdateRequest request) {
        Grievance grievance = findGrievanceOrThrow(id);

        GrievanceStatus current = grievance.getStatus();
        GrievanceStatus next = request.getNewStatus();

        if (!current.canTransitionTo(next)) {
            throw new InvalidTransitionException(current, next);
        }

        GrievanceStatus status = next;
        grievance.setStatus(status);

        LocalDateTime updatedAt = LocalDateTime.now();
        grievance.setUpdatedAt(updatedAt);

        Grievance savedGrievance = grievanceRepository.save(grievance);
        return toResponse(savedGrievance);
    }

}
