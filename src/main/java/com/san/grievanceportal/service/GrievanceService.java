package com.san.grievanceportal.service;

import com.san.grievanceportal.dto.GrievanceRequest;
import com.san.grievanceportal.dto.GrievanceResponse;
import com.san.grievanceportal.exception.GrievanceNotFoundException;
import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.model.Role;
import com.san.grievanceportal.repository.GrievanceRepository;
import com.san.grievanceportal.dto.StatusUpdateRequest;
import com.san.grievanceportal.exception.InvalidTransitionException;
import com.san.grievanceportal.repository.UserRepository;
import com.san.grievanceportal.model.User;
import org.springframework.security.access.AccessDeniedException;
import com.san.grievanceportal.dto.AssignRequest;
import com.san.grievanceportal.exception.CoordinatorNotFoundException;
import com.san.grievanceportal.dto.HistoryResponse;
import com.san.grievanceportal.model.GrievanceHistory;
import com.san.grievanceportal.repository.GrievanceHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GrievanceService {
    private final GrievanceRepository grievanceRepository;
    private final UserRepository userRepository;
    private final GrievanceHistoryRepository historyRepository;

    public GrievanceService(GrievanceRepository grievanceRepository,
                            UserRepository userRepository,
                            GrievanceHistoryRepository historyRepository) {
        this.grievanceRepository = grievanceRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    @Transactional
    public GrievanceResponse createGrievance(GrievanceRequest grievanceRequest, String email) {
        LocalDateTime now = LocalDateTime.now();
        User submitter = findUserByEmail(email);

        Grievance grievance = new Grievance();
        grievance.setTitle(grievanceRequest.getTitle());
        grievance.setDescription(grievanceRequest.getDescription());
        grievance.setStatus(GrievanceStatus.SUBMITTED);
        grievance.setSubmittedBy(submitter);
        grievance.setCreatedAt(now);
        grievance.setUpdatedAt(now);

        Grievance saved = grievanceRepository.save(grievance);
        recordHistory(saved, null, GrievanceStatus.SUBMITTED, submitter);

        return toResponse(saved);
    }

    public List<GrievanceResponse> getAllGrievances(String email) {
        User user = findUserByEmail(email);

        List<Grievance> grievances = isStaff(user)
                ? grievanceRepository.findAll()
                : grievanceRepository.findBySubmittedBy(user);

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

    public GrievanceResponse assignGrievance(Long id, AssignRequest request) {
        Grievance grievance = findGrievanceOrThrow(id);

        User coordinator = userRepository.findById(request.getCoordinatorId())
                .filter(user -> user.getRole() == Role.COORDINATOR)
                .orElseThrow(() -> new CoordinatorNotFoundException(request.getCoordinatorId()));

        grievance.setAssignedTo(coordinator);
        grievance.setUpdatedAt(LocalDateTime.now());

        return toResponse(grievanceRepository.save(grievance));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
    }

    private boolean isStaff(User user) {
        return user.getRole() == Role.COORDINATOR || user.getRole() == Role.ADMIN;
    }

    private void checkAccess(User user, Grievance grievance) {
        if (isStaff(user)) {
            return;
        }
        User owner = grievance.getSubmittedBy();
        if (owner == null || !owner.getId().equals(user.getId())) {
            throw new AccessDeniedException("You can only access your own grievances");
        }
    }

    private void recordHistory(Grievance grievance, GrievanceStatus oldStatus,
                               GrievanceStatus newStatus, User changedBy) {
        GrievanceHistory history = new GrievanceHistory();
        history.setGrievance(grievance);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setChangedAt(LocalDateTime.now());
        historyRepository.save(history);
    }

    public GrievanceResponse getGrievanceById(Long id, String email) {
        Grievance grievance = findGrievanceOrThrow(id);
        checkAccess(findUserByEmail(email), grievance);
        return toResponse(grievance);
    }

    public GrievanceResponse updateGrievance(Long id, GrievanceRequest grievanceRequest, String email) {
        Grievance grievance = findGrievanceOrThrow(id);
        checkAccess(findUserByEmail(email), grievance);

        grievance.setTitle(grievanceRequest.getTitle());
        grievance.setDescription(grievanceRequest.getDescription());
        grievance.setUpdatedAt(LocalDateTime.now());

        return toResponse(grievanceRepository.save(grievance));
    }

    @Transactional
    public void deleteGrievance(Long id) {
        Grievance grievance = findGrievanceOrThrow(id);
        historyRepository.deleteByGrievance(grievance);
        grievanceRepository.delete(grievance);
    }

    // changedByEmail == null means the change was made by the system (e.g. the scheduler)
    @Transactional
    public GrievanceResponse updateStatus(Long id, StatusUpdateRequest request, String changedByEmail) {
        Grievance grievance = findGrievanceOrThrow(id);

        GrievanceStatus current = grievance.getStatus();
        GrievanceStatus next = request.getNewStatus();

        if (!current.canTransitionTo(next)) {
            throw new InvalidTransitionException(current, next);
        }

        User changedBy = (changedByEmail == null) ? null : findUserByEmail(changedByEmail);

        grievance.setStatus(next);
        grievance.setUpdatedAt(LocalDateTime.now());
        Grievance saved = grievanceRepository.save(grievance);

        recordHistory(saved, current, next, changedBy);

        return toResponse(saved);
    }

    public List<HistoryResponse> getHistory(Long id, String email) {
        Grievance grievance = findGrievanceOrThrow(id);
        checkAccess(findUserByEmail(email), grievance);

        List<HistoryResponse> responses = new ArrayList<>();
        for (GrievanceHistory history : historyRepository.findByGrievanceOrderByIdDesc(grievance)) {
            HistoryResponse response = new HistoryResponse();
            response.setId(history.getId());
            response.setOldStatus(history.getOldStatus());
            response.setNewStatus(history.getNewStatus());
            response.setChangedBy(history.getChangedBy() == null ? "SYSTEM" : history.getChangedBy().getEmail());
            response.setChangedAt(history.getChangedAt());
            responses.add(response);
        }
        return responses;
    }
}