package io.tany.signalforge.platform.workflow.controller;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.platform.agentworkflow.service.AgentWorkflowService;
import io.tany.signalforge.platform.workflow.dto.WorkflowResponse;
import io.tany.signalforge.platform.workflow.service.WorkflowService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workflow")
@Validated
public class WorkflowController {

    private final WorkflowService workflowService;
    private final AgentWorkflowService agentWorkflowService;

    public WorkflowController(WorkflowService workflowService, AgentWorkflowService agentWorkflowService) {
        this.workflowService = workflowService;
        this.agentWorkflowService = agentWorkflowService;
    }

    @PostMapping
    public ResponseEntity<WorkflowResponse> startWorkflow(@RequestBody @Valid UUID missionId) {
        WorkflowResponse response = workflowService.startWorkflow(missionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{missionId}")
    public ResponseEntity<WorkflowResponse> getWorkflow(@PathVariable UUID missionId) {
        WorkflowResponse response = workflowService.getWorkflow(missionId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{missionId}/execute-next")
    public ResponseEntity<AgentResponse> executeNextStage(@PathVariable UUID missionId) {
        return ResponseEntity.ok(agentWorkflowService.executeNextStage(missionId));
    }

    @PutMapping("/{missionId}")
    public ResponseEntity<WorkflowResponse> updateWorkflow(@PathVariable UUID missionId, @RequestBody @Valid WorkflowStatus status) {
        WorkflowResponse response = workflowService.updateWorkflow(missionId, status);
        return ResponseEntity.ok(response);
    }
}
