package io.tany.signalforge.platform.agentworkflow;

import io.tany.signalforge.agent.runtime.client.AgentRuntimeClient;
import io.tany.signalforge.agent.runtime.client.dto.AgentResponse;
import io.tany.signalforge.common.exception.AgentExecutionException;
import io.tany.signalforge.contracts.enums.WorkflowStatus;
import io.tany.signalforge.contracts.workflow.WorkflowStage;
import io.tany.signalforge.platform.agentworkflow.entity.AgentStageStatus;
import io.tany.signalforge.platform.agentworkflow.service.AgentStageExecutionService;
import io.tany.signalforge.platform.agentworkflow.service.AgentWorkflowService;
import io.tany.signalforge.platform.config.TestConfig;
import io.tany.signalforge.platform.mission.dto.CreateMissionRequest;
import io.tany.signalforge.platform.mission.service.MissionService;
import io.tany.signalforge.platform.workflow.service.WorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:stagehistory;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(TestConfig.class)
class AgentStageExecutionTest {
    @Autowired MissionService missions;
    @Autowired WorkflowService workflows;
    @Autowired AgentWorkflowService agents;
    @Autowired AgentStageExecutionService history;
    @Autowired AgentRuntimeClient runtime;
    @Autowired tools.jackson.databind.ObjectMapper mapper;

    @BeforeEach
    void configureRuntime() {
        reset(runtime);
        when(runtime.executeAgent(any(), any(), any(), nullable(String.class), anyMap()))
                .thenReturn(AgentResponse.builder().status("COMPLETED").output("result").build());
    }

    private UUID startMission() {
        var request = new CreateMissionRequest();
        request.setTitle("Mission");
        request.setObjective("Research solar energy");
        request.setDocumentText("source text");
        var id = missions.createMission(request).getId();
        workflows.startWorkflow(id);
        return id;
    }

    @Test
    void recordsEachStageAndRetryWithInputsAndOutputs() {
        UUID mission = startMission();
        UUID workflow = workflows.getWorkflow(mission).getExecutionId();
        agents.executeNextStage(mission);
        agents.retryStage(mission, WorkflowStage.RESEARCH);
        agents.executeNextStage(mission);
        agents.executeNextStage(mission);

        var entries = history.history(mission);
        assertThat(entries).hasSize(4);
        assertThat(entries).extracting(e -> e.stage()).containsExactly(
                WorkflowStage.RESEARCH, WorkflowStage.RESEARCH, WorkflowStage.FACT_CHECK, WorkflowStage.WRITING);
        assertThat(entries).extracting(e -> e.attemptNumber()).containsExactly(1, 2, 1, 1);
        assertThat(entries).allSatisfy(e -> {
            assertThat(e.workflowId()).isEqualTo(workflow);
            assertThat(e.status()).isEqualTo(AgentStageStatus.COMPLETED);
            assertThat(e.inputJson()).contains("Research solar energy", "source text");
            assertThat(e.output()).isEqualTo("result");
            assertThat(e.completedAt()).isNotNull();
        });
        verify(runtime).executeAgent(eq(mission), eq(WorkflowStage.RESEARCH), eq(entries.getFirst().id()),
                eq("Research solar energy"), eq(Map.of("documentText", "source text")));
        assertThat(workflows.getWorkflow(mission).getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
    }

    @Test
    void forwardsExactLatestOutputsAndRecordsTheSameVariables() {
        UUID mission = startMission();
        String research = "  Revised findings\nRetrieved news sources\n\"solar\"  ";
        String sources = "News | https://example.org/news\nExcerpt\nRetrieved news sources\nMore details";
        String claims = "Verified\nclaim 1";
        when(runtime.executeAgent(eq(mission), any(), any(), anyString(), anyMap()))
                .thenReturn(AgentResponse.builder().status("COMPLETED").output("old").sources("old sources").build(),
                        AgentResponse.builder().status("COMPLETED").output(research).sources(sources).build(),
                        AgentResponse.builder().status("COMPLETED").output(claims).build(),
                        AgentResponse.builder().status("COMPLETED").output("draft").build());
        agents.executeNextStage(mission);
        agents.retryStage(mission, WorkflowStage.RESEARCH);
        agents.executeNextStage(mission);
        agents.executeNextStage(mission);

        var entries = history.history(mission);
        Map<String, Object> fact = Map.of("documentText", "source text", "researchOutput", research, "sources", sources);
        Map<String, Object> writing = Map.of("documentText", "source text", "researchOutput", research,
                "verifiedClaims", claims, "sources", sources);
        verify(runtime).executeAgent(eq(mission), eq(WorkflowStage.FACT_CHECK), any(), anyString(), eq(fact));
        verify(runtime).executeAgent(eq(mission), eq(WorkflowStage.WRITING), any(), anyString(), eq(writing));
        assertThat(mapper.readTree(entries.get(2).inputJson()).get("variables")).isEqualTo(mapper.valueToTree(fact));
        assertThat(mapper.readTree(entries.get(3).inputJson()).get("variables")).isEqualTo(mapper.valueToTree(writing));
    }

    @Test
    void rejectsPrerequisitesFromEarlierWorkflowForSameMission() {
        UUID mission = startMission();
        agents.executeNextStage(mission);
        agents.executeNextStage(mission);
        agents.executeNextStage(mission);
        workflows.startWorkflow(mission);
        assertThatThrownBy(() -> agents.retryStage(mission, WorkflowStage.FACT_CHECK))
                .isInstanceOf(ResponseStatusException.class).hasMessageContaining("Missing completed RESEARCH");
        assertThat(history.history(mission)).hasSize(3);
        verify(runtime, times(3)).executeAgent(any(), any(), any(), anyString(), anyMap());
    }

    @Test
    void persistsFailureWhenRuntimeThrows() {
        UUID mission = startMission();
        when(runtime.executeAgent(any(), any(), any(), anyString(), anyMap()))
                .thenThrow(new AgentExecutionException("runtime unavailable"));
        assertThatThrownBy(() -> agents.executeNextStage(mission))
                .isInstanceOf(AgentExecutionException.class);
        var entry = history.history(mission).getFirst();
        assertThat(entry.status()).isEqualTo(AgentStageStatus.FAILED);
        assertThat(entry.errorMessage()).contains("runtime unavailable");
        assertThat(entry.completedAt()).isNotNull();
        assertThat(workflows.getWorkflow(mission).getStatus()).isEqualTo(WorkflowStatus.FAILED);
    }

    @Test
    void recordsFailedResponseAndBlocksConcurrentAttempts() {
        UUID mission = startMission();
        UUID workflow = workflows.getWorkflow(mission).getExecutionId();
        UUID running = history.start(mission, workflow, WorkflowStage.RESEARCH, "input", Map.of(), false);
        assertThat(history.history(mission).getFirst().status()).isEqualTo(AgentStageStatus.RUNNING);
        assertThatThrownBy(() -> history.start(mission, workflow, WorkflowStage.RESEARCH, "input", Map.of(), false))
                .isInstanceOf(ResponseStatusException.class);
        history.finish(running, AgentStageStatus.FAILED, null, "test cleanup", null);

        when(runtime.executeAgent(any(), any(), any(), anyString(), anyMap()))
                .thenReturn(AgentResponse.builder().status("FAILED").output("no evidence").build());
        agents.executeNextStage(mission);
        assertThat(history.history(mission)).hasSize(2);
        assertThat(history.history(mission).getLast().output()).isEqualTo("no evidence");
        assertThat(history.history(mission).getLast().attemptNumber()).isEqualTo(2);
        assertThat(workflows.getWorkflow(mission).getStatus()).isEqualTo(WorkflowStatus.FAILED);
    }
}
