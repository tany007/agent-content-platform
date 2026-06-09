package io.tany.signalforge.platform.approval.controller;

import io.tany.signalforge.platform.approval.dto.ApprovalRequest;
import io.tany.signalforge.platform.approval.dto.ApprovalResponse;
import io.tany.signalforge.platform.approval.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/approvals")
@Validated
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    /**
     * Create a new approval.
     */
    @PostMapping
    public ResponseEntity<ApprovalResponse> createApproval(@Valid @RequestBody ApprovalRequest request) {
        ApprovalResponse response = approvalService.createApproval(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get the latest approval by mission ID.
     */
    @GetMapping("/{missionId}")
    public ResponseEntity<ApprovalResponse> getApproval(@PathVariable UUID missionId) {
        ApprovalResponse response = approvalService.getApproval(missionId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get approval history by mission ID.
     */
    @GetMapping("/{missionId}/history")
    public ResponseEntity<List<ApprovalResponse>> getApprovalHistory(@PathVariable UUID missionId) {
        List<ApprovalResponse> responses = approvalService.getApprovalHistory(missionId);
        return ResponseEntity.ok(responses);
    }

    /**
     * Global handler for runtime exceptions - customize as needed.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        // Log the error properly in real production scenarios
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

}
