package io.tany.signalforge.platform.knowledge.repository;

import io.tany.signalforge.platform.knowledge.entity.KnowledgeItem;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface KnowledgeRepository extends JpaRepository<KnowledgeItem, UUID> {
    Optional<KnowledgeItem> findByIdAndScope(UUID id, String scope);

    @Query("""
            select k from KnowledgeItem k where k.scope = :scope and k.status = :status
            and (k.expiresAt is null or k.expiresAt > :now)
            """)
    List<KnowledgeItem> findCurrent(@Param("scope") String scope,
                                    @Param("status") KnowledgeStatus status,
                                    @Param("now") Instant now);
}
