package io.tany.signalforge.platform.workflow.repository;

import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowRepository extends JpaRepository<WorkflowExecution, UUID> {

    Optional<WorkflowExecution> findTopByMissionIdOrderByStartedAtDesc(UUID missionId);

    Optional<WorkflowExecution> findTopByMissionIdOrderByAttemptNumberDesc(UUID missionId);

    List<WorkflowExecution> findAllByMissionIdOrderByStartedAtDesc(UUID missionId);
}