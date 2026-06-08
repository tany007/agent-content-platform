package io.tany.signalforge.platform.publishing.Repository;

import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.PublishingStatus;
import io.tany.signalforge.platform.publishing.entity.PublishedContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PublishingRepository extends JpaRepository<PublishedContent, UUID> {

    List<PublishedContent> findAllByMissionId(UUID missionId);

    // prevent duplicate publications to the same platform
    Optional<PublishedContent> findByMissionIdAndPlatform(UUID missionId, PublishingPlatform platform);
}
