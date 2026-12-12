package com.san.grievanceportal.service;

import com.san.grievanceportal.dto.GrievanceResponse;
import com.san.grievanceportal.dto.StatusUpdateRequest;
import com.san.grievanceportal.exception.InvalidTransitionException;
import com.san.grievanceportal.model.Grievance;
import com.san.grievanceportal.model.GrievanceHistory;
import com.san.grievanceportal.model.GrievanceStatus;
import com.san.grievanceportal.model.Role;
import com.san.grievanceportal.model.User;
import com.san.grievanceportal.repository.GrievanceHistoryRepository;
import com.san.grievanceportal.repository.GrievanceRepository;
import com.san.grievanceportal.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GrievanceServiceStatusTest {

    @Mock
    private GrievanceRepository grievanceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GrievanceHistoryRepository historyRepository;

    @InjectMocks
    private GrievanceService grievanceService;

    private StatusUpdateRequest request(GrievanceStatus newStatus) {
        StatusUpdateRequest request = new StatusUpdateRequest();
        request.setNewStatus(newStatus);
        return request;
    }

    private Grievance grievance(Long id, GrievanceStatus status) {
        Grievance grievance = new Grievance();
        grievance.setId(id);
        grievance.setTitle("Wifi down");
        grievance.setDescription("Block C has no wifi");
        grievance.setStatus(status);
        return grievance;
    }

    @Test
    void updateStatus_illegalMove_throwsAndSavesNothing() {
        when(grievanceRepository.findById(1L))
                .thenReturn(Optional.of(grievance(1L, GrievanceStatus.SUBMITTED)));

        assertThrows(InvalidTransitionException.class,
                () -> grievanceService.updateStatus(1L, request(GrievanceStatus.CLOSED), "coord@test.com"));

        verify(grievanceRepository, never()).save(any(Grievance.class));
        verify(historyRepository, never()).save(any(GrievanceHistory.class));
    }

    @Test
    void updateStatus_legalMove_savesGrievanceAndHistory() {
        User coordinator = new User();
        coordinator.setId(2L);
        coordinator.setEmail("coord@test.com");
        coordinator.setRole(Role.COORDINATOR);

        when(grievanceRepository.findById(1L))
                .thenReturn(Optional.of(grievance(1L, GrievanceStatus.SUBMITTED)));
        when(userRepository.findByEmail("coord@test.com")).thenReturn(Optional.of(coordinator));
        when(grievanceRepository.save(any(Grievance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GrievanceResponse response =
                grievanceService.updateStatus(1L, request(GrievanceStatus.UNDER_REVIEW), "coord@test.com");

        assertEquals(GrievanceStatus.UNDER_REVIEW, response.getStatus());

        ArgumentCaptor<GrievanceHistory> captor = ArgumentCaptor.forClass(GrievanceHistory.class);
        verify(historyRepository).save(captor.capture());
        GrievanceHistory history = captor.getValue();
        assertEquals(GrievanceStatus.SUBMITTED, history.getOldStatus());
        assertEquals(GrievanceStatus.UNDER_REVIEW, history.getNewStatus());
        assertEquals(coordinator, history.getChangedBy());
        assertNotNull(history.getChangedAt());
    }

    @Test
    void updateStatus_bySystem_recordsNullChangedBy() {
        when(grievanceRepository.findById(1L))
                .thenReturn(Optional.of(grievance(1L, GrievanceStatus.IN_PROGRESS)));
        when(grievanceRepository.save(any(Grievance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GrievanceResponse response =
                grievanceService.updateStatus(1L, request(GrievanceStatus.ESCALATED), null);

        assertEquals(GrievanceStatus.ESCALATED, response.getStatus());
        verify(userRepository, never()).findByEmail(any());

        ArgumentCaptor<GrievanceHistory> captor = ArgumentCaptor.forClass(GrievanceHistory.class);
        verify(historyRepository).save(captor.capture());
        GrievanceHistory history = captor.getValue();
        assertEquals(GrievanceStatus.IN_PROGRESS, history.getOldStatus());
        assertEquals(GrievanceStatus.ESCALATED, history.getNewStatus());
        assertNull(history.getChangedBy());
    }
}