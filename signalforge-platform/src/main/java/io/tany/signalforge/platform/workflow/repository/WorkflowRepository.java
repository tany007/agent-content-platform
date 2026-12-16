package io.tany.signalforge.platform.workflow.repository;

import io.tany.signalforge.platform.workflow.entity.WorkflowExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WorkflowRepository extends JpaRepository<WorkflowExecution, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WorkflowExecution w where w.id = :id")
    Optional<WorkflowExecution> findByIdForUpdate(@Param("id") UUID id);

    Optional<WorkflowExecution> findTopByMissionIdOrderByStartedAtDesc(UUID missionId);

    Optional<WorkflowExecution> findTopByMissionIdOrderByAttemptNumberDesc(UUID missionId);

    List<WorkflowExecution> findAllByMissionIdOrderByStartedAtDesc(UUID missionId);
}