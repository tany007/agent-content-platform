package io.tany.signalforge.platform.agentworkflow.controller;

import io.tany.signalforge.platform.agentworkflow.dto.AgentStageExecutionResponse;
import io.tany.signalforge.platform.agentworkflow.service.AgentStageExecutionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/workflow")
public class AgentStageHistoryController {
    private final AgentStageExecutionService executions;

    public AgentStageHistoryController(AgentStageExecutionService executions) {
        this.executions = executions;
    }

    @GetMapping("/{missionId}/stage-executions")
    public List<AgentStageExecutionResponse> history(@PathVariable UUID missionId) {
        return executions.history(missionId);
    }
}