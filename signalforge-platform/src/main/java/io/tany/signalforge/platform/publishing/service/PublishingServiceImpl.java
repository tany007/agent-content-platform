package io.tany.signalforge.platform.publishing.service;

import io.tany.signalforge.common.exception.PublishingNotFoundException;
import io.tany.signalforge.contracts.enums.PublishingPlatform;
import io.tany.signalforge.contracts.enums.PublishingStatus;
import io.tany.signalforge.platform.publishing.repository.PublishingRepository;
import io.tany.signalforge.platform.publishing.dto.PublishRequest;
import io.tany.signalforge.platform.publishing.dto.PublishResponse;
import io.tany.signalforge.platform.publishing.entity.PublishedContent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PublishingServiceImpl implements PublishingService {

    private final PublishingRepository publishingRepository;

    public PublishingServiceImpl(PublishingRepository publishingRepository) {
        this.publishingRepository = publishingRepository;
    }

    @Override
    public PublishResponse publish(PublishRequest request) {
        PublishedContent publishedContent = new PublishedContent();
        publishedContent.setMissionId(request.getMissionId());
        publishedContent.setPlatform(request.getPlatform());
        publishedContent.setStatus(PublishingStatus.PENDING);
        publishedContent.setPublishedAt(Instant.now());
        PublishedContent savedContent = publishingRepository.save(publishedContent);
        return PublishResponse.from(savedContent);
    }

    @Override
    public PublishResponse getPublishedContent(UUID publishId) {

        PublishedContent publishedContent = publishingRepository.findById(publishId)
                .orElseThrow(() -> new PublishingNotFoundException("Published content not found for publishId: " + publishId));

        return PublishResponse.from(publishedContent);
    }

    @Override
    public List<PublishResponse> getPublishedContentByMissionId(UUID missionId) {

        List<PublishedContent> publishedContents = publishingRepository.findAllByMissionId(missionId);
        return publishedContents.stream().map(PublishResponse::from).toList();
    }

    @Override
    public Optional<PublishResponse> findByMissionIdAndPlatform(UUID missionId, PublishingPlatform platform) {
        Optional<PublishedContent> publishedContent = publishingRepository.findByMissionIdAndPlatform(missionId, platform);
        return publishedContent.map(PublishResponse::from);
    }

    @Override
    public void markPublishing(UUID publishId){

        PublishedContent publishedContent = publishingRepository.findById(publishId)
                .orElseThrow(() -> new PublishingNotFoundException("Publishing record not found for publishId: " + publishId));

        publishedContent.setStatus(PublishingStatus.PUBLISHING);
        publishedContent.setPublishedAt(Instant.now());
        publishingRepository.save(publishedContent);
    }

    @Override
    public void markPublished(UUID publishId){

        PublishedContent publishedContent = publishingRepository.findById(publishId)
                .orElseThrow(() -> new PublishingNotFoundException("Publishing record not found for publishId: " + publishId));

        publishedContent.setStatus(PublishingStatus.PUBLISHED);
        publishedContent.setPublishedAt(Instant.now());
        publishingRepository.save(publishedContent);
    }

    @Override
    public void markFailed(UUID publishId){

        PublishedContent publishedContent = publishingRepository.findById(publishId)
                .orElseThrow(() -> new PublishingNotFoundException("Publishing record not found for publishId: " + publishId));

        publishedContent.setStatus(PublishingStatus.FAILED);
        publishedContent.setPublishedAt(Instant.now());
        publishingRepository.save(publishedContent);
    }
}
