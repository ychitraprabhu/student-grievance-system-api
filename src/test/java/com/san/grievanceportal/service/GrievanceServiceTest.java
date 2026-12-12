package com.san.grievanceportal.service;

import com.san.grievanceportal.dto.GrievanceRequest;
import com.san.grievanceportal.dto.GrievanceResponse;
import com.san.grievanceportal.exception.GrievanceNotFoundException;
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
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GrievanceServiceTest {

    @Mock
    private GrievanceRepository grievanceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GrievanceHistoryRepository historyRepository;

    @InjectMocks
    private GrievanceService grievanceService;

    private User user(Long id, String email, Role role) {
        User user = new User();
        user.setId(id);
        user.setName("Test User");
        user.setEmail(email);
        user.setRole(role);
        return user;
    }

    private Grievance grievance(Long id, GrievanceStatus status, User owner) {
        Grievance grievance = new Grievance();
        grievance.setId(id);
        grievance.setTitle("Wifi down");
        grievance.setDescription("Block C has no wifi");
        grievance.setStatus(status);
        grievance.setSubmittedBy(owner);
        return grievance;
    }

    // ---------- create ----------

    @Test
    void createGrievance_savesAsSubmittedAndRecordsHistory() {
        User student = user(1L, "san@test.com", Role.STUDENT);
        when(userRepository.findByEmail("san@test.com")).thenReturn(Optional.of(student));
        when(grievanceRepository.save(any(Grievance.class))).thenAnswer(invocation -> {
            Grievance saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        GrievanceRequest request = new GrievanceRequest();
        request.setTitle("Wifi down");
        request.setDescription("Block C has no wifi");

        GrievanceResponse response = grievanceService.createGrievance(request, "san@test.com");

        assertEquals(10L, response.getId());
        assertEquals(GrievanceStatus.SUBMITTED, response.getStatus());
        assertEquals("san@test.com", response.getSubmittedByEmail());

        ArgumentCaptor<GrievanceHistory> captor = ArgumentCaptor.forClass(GrievanceHistory.class);
        verify(historyRepository).save(captor.capture());
        GrievanceHistory history = captor.getValue();
        assertNull(history.getOldStatus());
        assertEquals(GrievanceStatus.SUBMITTED, history.getNewStatus());
        assertEquals(student, history.getChangedBy());
    }

    // ---------- get by id ----------

    @Test
    void getGrievanceById_missing_throwsNotFound() {
        when(grievanceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(GrievanceNotFoundException.class,
                () -> grievanceService.getGrievanceById(99L, "san@test.com"));
    }

    @Test
    void getGrievanceById_ownerCanRead() {
        User owner = user(1L, "san@test.com", Role.STUDENT);
        when(grievanceRepository.findById(5L))
                .thenReturn(Optional.of(grievance(5L, GrievanceStatus.SUBMITTED, owner)));
        when(userRepository.findByEmail("san@test.com")).thenReturn(Optional.of(owner));

        GrievanceResponse response = grievanceService.getGrievanceById(5L, "san@test.com");

        assertEquals(5L, response.getId());
    }

    @Test
    void getGrievanceById_otherStudentIsDenied() {
        User owner = user(1L, "san@test.com", Role.STUDENT);
        User other = user(2L, "other@test.com", Role.STUDENT);
        when(grievanceRepository.findById(5L))
                .thenReturn(Optional.of(grievance(5L, GrievanceStatus.SUBMITTED, owner)));
        when(userRepository.findByEmail("other@test.com")).thenReturn(Optional.of(other));

        assertThrows(AccessDeniedException.class,
                () -> grievanceService.getGrievanceById(5L, "other@test.com"));
    }

    @Test
    void getGrievanceById_staffCanReadAnyGrievance() {
        User owner = user(1L, "san@test.com", Role.STUDENT);
        User coordinator = user(2L, "coord@test.com", Role.COORDINATOR);
        when(grievanceRepository.findById(5L))
                .thenReturn(Optional.of(grievance(5L, GrievanceStatus.SUBMITTED, owner)));
        when(userRepository.findByEmail("coord@test.com")).thenReturn(Optional.of(coordinator));

        GrievanceResponse response = grievanceService.getGrievanceById(5L, "coord@test.com");

        assertEquals(5L, response.getId());
    }

    // ---------- list ----------

    @Test
    void getAllGrievances_studentSeesOnlyOwn() {
        User student = user(1L, "san@test.com", Role.STUDENT);
        when(userRepository.findByEmail("san@test.com")).thenReturn(Optional.of(student));
        when(grievanceRepository.findBySubmittedBy(student))
                .thenReturn(List.of(grievance(5L, GrievanceStatus.SUBMITTED, student)));

        List<GrievanceResponse> responses = grievanceService.getAllGrievances("san@test.com");

        assertEquals(1, responses.size());
        verify(grievanceRepository, never()).findAll();
    }

    @Test
    void getAllGrievances_staffSeesEverything() {
        User coordinator = user(2L, "coord@test.com", Role.COORDINATOR);
        User student = user(1L, "san@test.com", Role.STUDENT);
        when(userRepository.findByEmail("coord@test.com")).thenReturn(Optional.of(coordinator));
        when(grievanceRepository.findAll()).thenReturn(List.of(
                grievance(5L, GrievanceStatus.SUBMITTED, student),
                grievance(6L, GrievanceStatus.IN_PROGRESS, student)));

        List<GrievanceResponse> responses = grievanceService.getAllGrievances("coord@test.com");

        assertEquals(2, responses.size());
        verify(grievanceRepository, never()).findBySubmittedBy(any(User.class));
    }

    // ---------- update ----------

    @Test
    void updateGrievance_ownerChangesTitleAndDescription() {
        User owner = user(1L, "san@test.com", Role.STUDENT);
        Grievance existing = grievance(5L, GrievanceStatus.SUBMITTED, owner);
        when(grievanceRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(userRepository.findByEmail("san@test.com")).thenReturn(Optional.of(owner));
        when(grievanceRepository.save(any(Grievance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GrievanceRequest request = new GrievanceRequest();
        request.setTitle("New title");
        request.setDescription("New description");

        GrievanceResponse response = grievanceService.updateGrievance(5L, request, "san@test.com");

        assertEquals("New title", response.getTitle());
        assertEquals("New description", response.getDescription());
    }

    // ---------- delete ----------

    @Test
    void deleteGrievance_removesHistoryBeforeGrievance() {
        Grievance existing = grievance(5L, GrievanceStatus.SUBMITTED, null);
        when(grievanceRepository.findById(5L)).thenReturn(Optional.of(existing));

        grievanceService.deleteGrievance(5L);

        InOrder order = inOrder(historyRepository, grievanceRepository);
        order.verify(historyRepository).deleteByGrievance(existing);
        order.verify(grievanceRepository).delete(existing);
    }

    @Test
    void deleteGrievance_missing_throwsAndDeletesNothing() {
        when(grievanceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(GrievanceNotFoundException.class, () -> grievanceService.deleteGrievance(99L));

        verify(grievanceRepository, never()).delete(any(Grievance.class));
    }
}