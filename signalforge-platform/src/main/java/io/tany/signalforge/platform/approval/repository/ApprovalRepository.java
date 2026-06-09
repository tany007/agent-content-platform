package io.tany.signalforge.platform.approval.repository;

import io.tany.signalforge.platform.approval.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApprovalRepository extends JpaRepository<Approval, UUID> {

    Optional<Approval> findByMissionId(UUID missionId);

    Optional<Approval> findTopByMissionIdOrderByApprovedAtDesc(
            UUID missionId);

    List<Approval> findAllByMissionIdOrderByApprovedAtDesc(
            UUID missionId);
}
