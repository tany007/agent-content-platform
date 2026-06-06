package io.tany.signalforge.platform.workflow.controller;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.platform.workflow.dto.WorkflowResponse;
import io.tany.signalforge.platform.workflow.service.WorkflowService;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class WorkflowController {

    private final WorkflowService workflowService;

    public WorkflowController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/workflow")
    public WorkflowResponse startWorkflow(@RequestBody UUID missionId) {
        return workflowService.startWorkflow(missionId);
    }

    @GetMapping("/workflow/{missionId}")
    public WorkflowResponse getWorkflow(@PathVariable UUID missionId) {
        return workflowService.getWorkflow(missionId);
    }

    @PutMapping("/workflow/{missionId}")
    public WorkflowResponse updateWorkflow(@PathVariable UUID missionId, @RequestBody WorkflowStatus status) {
        return workflowService.updateWorkflow(missionId, status);
    }
}
