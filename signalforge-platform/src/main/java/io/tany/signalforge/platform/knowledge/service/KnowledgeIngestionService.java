package io.tany.signalforge.platform.knowledge.service;

import io.tany.signalforge.platform.knowledge.dto.*;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeItem;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeStatus;
import io.tany.signalforge.platform.knowledge.repository.KnowledgeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@Service
public class KnowledgeIngestionService {
    private final KnowledgeRepository repository;

    public KnowledgeIngestionService(KnowledgeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public KnowledgeResponse ingest(IngestKnowledgeRequest request) {
        validateSource(request.sourceUri());
        Instant now = Instant.now();
        if (request.expiresAt() != null && !request.expiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expiry must be in the future");
        }
        KnowledgeItem item = new KnowledgeItem();
        item.setScope(request.scope().trim());
        item.setTitle(request.title().trim());
        item.setContent(request.content().trim());
        item.setSourceUri(request.sourceUri().trim());
        item.setStatus(KnowledgeStatus.DRAFT);
        item.setCreatedAt(now);
        item.setExpiresAt(request.expiresAt());
        return KnowledgeResponse.from(repository.save(item));
    }

    @Transactional
    public KnowledgeResponse validate(UUID id, String scope, String actor) {
        KnowledgeItem item = find(id, scope);
        if (item.getStatus() != KnowledgeStatus.DRAFT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only drafts can be validated");
        }
        Instant now = Instant.now();
        if (item.getExpiresAt() != null && !item.getExpiresAt().isAfter(now)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Expired knowledge cannot be validated");
        }
        item.setStatus(KnowledgeStatus.VALIDATED);
        item.setValidatedAt(now);
        item.setValidatedBy(actor.trim());
        return KnowledgeResponse.from(repository.save(item));
    }

    @Transactional
    public KnowledgeResponse revoke(UUID id, String scope, String actor) {
        KnowledgeItem item = find(id, scope);
        if (item.getStatus() == KnowledgeStatus.REVOKED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Knowledge is already revoked");
        }
        item.setStatus(KnowledgeStatus.REVOKED);
        item.setRevokedAt(Instant.now());
        item.setRevokedBy(actor.trim());
        return KnowledgeResponse.from(repository.save(item));
    }

    @Transactional(readOnly = true)
    public KnowledgeResponse get(UUID id, String scope) {
        return KnowledgeResponse.from(find(id, scope));
    }

    private KnowledgeItem find(UUID id, String scope) {
        return repository.findByIdAndScope(id, scope.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Knowledge item not found"));
    }

    private void validateSource(String source) {
        try {
            URI uri = URI.create(source.trim());
            if (!("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source must be an HTTP or HTTPS URL");
        }
    }
}