package io.tany.signalforge.platform.workflow.repository;

import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkflowRepository extends JpaRepository<WorkflowExecution, UUID> {

    Optional<WorkflowExecution> findTopByMissionIdOrderByStartedAtDesc(UUID missionId);

    List<WorkflowExecution> findAllByMissionIdOrderByStartedAtDesc(UUID missionId);
}