package io.tany.signalforge.platform.knowledge.service;

import io.tany.signalforge.platform.knowledge.dto.*;
import io.tany.signalforge.platform.knowledge.entity.KnowledgeStatus;
import io.tany.signalforge.platform.knowledge.repository.KnowledgeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class KnowledgeRetrievalService {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private static final Set<String> STOP_WORDS = Set.of("a", "an", "and", "are", "as", "at", "be",
            "by", "for", "from", "in", "is", "it", "of", "on", "or", "the", "to", "what", "with");
    private final KnowledgeRepository repository;

    public KnowledgeRetrievalService(KnowledgeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<KnowledgeMatch> retrieve(KnowledgeQuery query) {
        Set<String> terms = terms(query.query());
        if (terms.isEmpty()) return List.of();
        return repository.findCurrent(query.scope().trim(), KnowledgeStatus.VALIDATED, Instant.now()).stream()
                .map(item -> {
                    Set<String> matches = new TreeSet<>(terms(item.getTitle() + " " + item.getContent()));
                    matches.retainAll(terms);
                    return new KnowledgeMatch(KnowledgeResponse.from(item),
                            (double) matches.size() / terms.size(), Collections.unmodifiableSet(matches));
                })
                .filter(match -> !match.matchedTerms().isEmpty())
                .sorted(Comparator.comparingDouble(KnowledgeMatch::queryCoverage).reversed()
                        .thenComparing(match -> match.item().validatedAt(), Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(match -> match.item().id()))
                .limit(query.resultLimit())
                .toList();
    }

    static Set<String> terms(String value) {
        Set<String> result = new TreeSet<>();
        var matcher = WORD.matcher(value.toLowerCase(Locale.ROOT));
        while (matcher.find()) {
            String term = matcher.group();
            if (!STOP_WORDS.contains(term)) result.add(term);
        }
        return result;
    }
}