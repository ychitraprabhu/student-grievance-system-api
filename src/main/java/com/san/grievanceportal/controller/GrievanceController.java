package com.san.grievanceportal.controller;

import com.san.grievanceportal.dto.*;
import com.san.grievanceportal.service.GrievanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class GrievanceController {
    private final GrievanceService grievanceService;

    public GrievanceController(GrievanceService grievanceService) {
        this.grievanceService = grievanceService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/api/grievances")
    public ResponseEntity<GrievanceResponse> createGrievance(@Valid @RequestBody GrievanceRequest request,
                                                             Authentication authentication) {
        GrievanceResponse response = grievanceService.createGrievance(request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/api/grievances")
    public ResponseEntity<List<GrievanceResponse>> getGrievances(Authentication authentication) {
        List<GrievanceResponse> grievancesResponse = grievanceService.getAllGrievances(authentication.getName());
        return new ResponseEntity<>(grievancesResponse, HttpStatus.OK);
    }

    @GetMapping("/api/grievances/{id}")
    public ResponseEntity<GrievanceResponse> findGrievance(@PathVariable Long id,
                                                           Authentication authentication) {
        GrievanceResponse response = grievanceService.getGrievanceById(id, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/api/grievances/{id}")
    public ResponseEntity<GrievanceResponse> updateGrievance(@PathVariable Long id,
                                                             @Valid @RequestBody GrievanceRequest request,
                                                             Authentication authentication) {
        GrievanceResponse response = grievanceService.updateGrievance(id, request, authentication.getName());

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/api/grievances/{id}")
    public ResponseEntity<Void> deleteGrievance(@PathVariable Long id) {
        grievanceService.deleteGrievance(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('COORDINATOR','ADMIN')")
    @PatchMapping("/api/grievances/{id}/status")
    public ResponseEntity<GrievanceResponse> updateStatus(@PathVariable Long id,
                                                          @Valid @RequestBody StatusUpdateRequest request,
                                                          Authentication authentication) {
        GrievanceResponse response = grievanceService.updateStatus(id, request, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/api/grievances/{id}/assign")
    public ResponseEntity<GrievanceResponse> assignGrievance(@PathVariable Long id,
                                                             @Valid @RequestBody AssignRequest request) {
        GrievanceResponse response = grievanceService.assignGrievance(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/api/grievances/{id}/history")
    public ResponseEntity<List<HistoryResponse>> getHistory(@PathVariable Long id,
                                                            Authentication authentication) {
        List<HistoryResponse> response = grievanceService.getHistory(id, authentication.getName());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}