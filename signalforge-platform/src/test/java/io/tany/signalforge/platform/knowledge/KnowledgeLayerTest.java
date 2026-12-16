package io.tany.signalforge.platform.knowledge;

import io.tany.signalforge.platform.knowledge.dto.*;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeStatus;
import io.tany.signalforge.platform.knowledge.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import io.tany.signalforge.platform.config.TestConfig;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:knowledge;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(TestConfig.class)
@Transactional
class KnowledgeLayerTest {
    @Autowired KnowledgeIngestionService ingestion;
    @Autowired KnowledgeRetrievalService retrieval;
    @Autowired KnowledgeAssessmentService assessment;

    private KnowledgeResponse ingest(String scope, String title, String content, Instant expiry) {
        return ingestion.ingest(new IngestKnowledgeRequest(scope, title, content,
                "https://example.org/evidence", expiry));
    }

    @Test
    void validatesRetrievesAndRevokesWithinScope() {
        var draft = ingest("team-a", "Solar energy", "Solar panels generate electricity", null);
        var query = new KnowledgeQuery("team-a", "solar electricity", null);
        assertThat(draft.status()).isEqualTo(KnowledgeStatus.DRAFT);
        assertThat(retrieval.retrieve(query)).isEmpty();
        assertThatThrownBy(() -> ingestion.validate(draft.id(), "team-b", "reviewer"))
                .isInstanceOf(ResponseStatusException.class);
        var validated = ingestion.validate(draft.id(), "team-a", "reviewer");
        assertThat(validated.status()).isEqualTo(KnowledgeStatus.VALIDATED);
        assertThat(validated.validatedBy()).isEqualTo("reviewer");
        assertThat(retrieval.retrieve(query)).hasSize(1);
        assertThat(retrieval.retrieve(new KnowledgeQuery("team-b", "solar", null))).isEmpty();
        assertThat(assessment.assess(query).recommendation()).isEqualTo(KnowledgeAssessment.Recommendation.REUSE);
        assertThat(assessment.assess(new KnowledgeQuery("team-a", "solar batteries", null)).recommendation())
                .isEqualTo(KnowledgeAssessment.Recommendation.PARTIAL_RESEARCH);
        assertThat(assessment.assess(new KnowledgeQuery("team-a", "wind", null)).recommendation())
                .isEqualTo(KnowledgeAssessment.Recommendation.FULL_RESEARCH);
        assertThat(ingestion.revoke(draft.id(), "team-a", "reviewer").status()).isEqualTo(KnowledgeStatus.REVOKED);
        assertThat(retrieval.retrieve(query)).isEmpty();
        assertThatThrownBy(() -> ingestion.validate(draft.id(), "team-a", "reviewer"))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void excludesExpiredEvidenceAndRejectsInvalidSources() {
        assertThatThrownBy(() -> ingest("team-a", "Solar", "Evidence", Instant.now().minusSeconds(1)))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> ingestion.ingest(new IngestKnowledgeRequest(
                "team-a", "Solar", "Evidence", "file:///private", null)))
                .isInstanceOf(ResponseStatusException.class);
        var item = ingest("team-a", "Solar", "Evidence", Instant.now().plusSeconds(3600));
        ingestion.validate(item.id(), "team-a", "reviewer");
        // Expiry is checked on every retrieval, even after validation.
        var stored = repositoryItem(item.id());
        stored.setExpiresAt(Instant.now().minusSeconds(1));
        assertThat(retrieval.retrieve(new KnowledgeQuery("team-a", "solar", null))).isEmpty();
    }

    @Autowired io.tany.signalforge.platform.knowledge.repository.KnowledgeRepository repository;

    private io.tany.signalforge.platform.knowledge.entity.KnowledgeItem repositoryItem(java.util.UUID id) {
        return repository.findById(id).orElseThrow();
    }

    @Test
    void ranksAndLimitsMatches() {
        var first = ingest("rank", "Solar electricity", "Solar electricity evidence", null);
        var second = ingest("rank", "Solar", "Other information", null);
        ingestion.validate(first.id(), "rank", "reviewer");
        ingestion.validate(second.id(), "rank", "reviewer");
        var matches = retrieval.retrieve(new KnowledgeQuery("rank", "solar electricity", 1));
        assertThat(matches).hasSize(1);
        assertThat(matches.getFirst().item().id()).isEqualTo(first.id());
        assertThat(matches.getFirst().queryCoverage()).isEqualTo(1.0);
        assertThat(assessment.assess(new KnowledgeQuery("rank", "the and", null)).recommendation())
                .isEqualTo(KnowledgeAssessment.Recommendation.FULL_RESEARCH);
    }
}