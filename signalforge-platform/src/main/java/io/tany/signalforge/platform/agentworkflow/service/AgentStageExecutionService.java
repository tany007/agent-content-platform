package io.tany.signalforge.platform.agentworkflow.service;

import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.agentworkflow.dto.AgentStageExecutionResponse;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageExecution;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageStatus;
import io.tany.signalforge.platform.agentworkflow.repository.AgentStageExecutionRepository;
import io.tany.signalforge.platform.workflow.repository.WorkflowRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AgentStageExecutionService {
    private final AgentStageExecutionRepository repository;
    private final WorkflowRepository workflows;
    private final ObjectMapper mapper;

    public AgentStageExecutionService(AgentStageExecutionRepository repository, WorkflowRepository workflows, ObjectMapper mapper) {
        this.repository = repository;
        this.workflows = workflows;
        this.mapper = mapper;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public UUID start(UUID missionId, UUID workflowId, WorkflowStage stage, String input,
                      Map<String, Object> variables, boolean retry) {
        return startWithInputs(missionId, workflowId, stage, input, variables, retry).id();
    }

    public record StartedStage(UUID id, Map<String, Object> variables) {}

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public StartedStage startWithInputs(UUID missionId, UUID workflowId, WorkflowStage stage, String input,
                                        Map<String, Object> supplied, boolean retry) {
        var workflow = workflows.findByIdForUpdate(workflowId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Workflow not found"));
        if (!workflow.getMissionId().equals(missionId) || workflow.getStatus() != WorkflowStatus.RUNNING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Workflow is not running for this mission");
        }
        if (stage != WorkflowStage.RESEARCH && stage != WorkflowStage.FACT_CHECK && stage != WorkflowStage.WRITING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stage is not executable by an agent");
        }
        var expected = workflow.getCurrentStage() == null ? WorkflowStage.RESEARCH : workflow.getCurrentStage();
        if (!retry && stage != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Workflow stage has changed");
        }
        if (repository.existsByWorkflowIdAndStatus(workflowId, AgentStageStatus.RUNNING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An agent stage is already running");
        }
        var variables = new HashMap<>(supplied);
        if (stage == WorkflowStage.FACT_CHECK || stage == WorkflowStage.WRITING) {
            var research = completedStage(workflowId, WorkflowStage.RESEARCH);
            variables.put("researchOutput", research.getOutput());
            if (research.getSources() != null) {
                variables.put("sources", research.getSources());
            }
        }
        if (stage == WorkflowStage.WRITING) {
            variables.put("verifiedClaims", completedStage(workflowId, WorkflowStage.FACT_CHECK).getOutput());
        }
        int attempt = repository.findTopByWorkflowIdAndStageOrderByAttemptNumberDesc(workflowId, stage)
                .map(existing -> existing.getAttemptNumber() + 1).orElse(1);
        var execution = new AgentStageExecution();
        execution.setMissionId(missionId);
        execution.setWorkflowId(workflowId);
        execution.setStage(stage);
        execution.setAttemptNumber(attempt);
        execution.setStatus(AgentStageStatus.RUNNING);
        var payload = new java.util.LinkedHashMap<String, Object>();
        payload.put("input", input);
        payload.put("variables", variables);
        execution.setInputJson(mapper.writeValueAsString(payload));
        execution.setStartedAt(Instant.now());
        if (retry) {
            workflow.setCurrentStage(stage);
            workflows.save(workflow);
        }
        return new StartedStage(repository.saveAndFlush(execution).getId(), Map.copyOf(variables));
    }

    private AgentStageExecution completedStage(UUID workflowId, WorkflowStage stage) {
        return repository.findTopByWorkflowIdAndStageAndStatusOrderByAttemptNumberDesc(
                        workflowId, stage, AgentStageStatus.COMPLETED)
                .filter(entry -> entry.getOutput() != null && !entry.getOutput().isBlank())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                        "Missing completed " + stage + " output for workflow " + workflowId));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void finish(UUID id, AgentStageStatus status, String output, String error, String sources) {
        if (status == AgentStageStatus.RUNNING || status == null) throw new IllegalArgumentException("Terminal status required");
        var execution = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stage execution not found"));
        if (execution.getStatus() != AgentStageStatus.RUNNING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stage execution is already finished");
        }
        execution.setStatus(status);
        execution.setOutput(output);
        if (status == AgentStageStatus.COMPLETED && execution.getStage() == WorkflowStage.RESEARCH) {
            execution.setSources(sources);
        }
        execution.setErrorMessage(error);
        execution.setCompletedAt(Instant.now());
        repository.save(execution);
    }

    @Transactional(readOnly = true)
    public List<AgentStageExecutionResponse> history(UUID missionId) {
        return repository.findAllByMissionIdOrderByStartedAtAscAttemptNumberAsc(missionId)
                .stream().map(AgentStageExecutionResponse::from).toList();
    }
}
