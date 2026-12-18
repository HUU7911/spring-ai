package com.huumod.ai.rag.ingestion;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IngestionStateRepository {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute("""
            CREATE TABLE IF NOT EXISTS rag_ingestion_state (
                source_key VARCHAR(255) PRIMARY KEY,
                content_hash VARCHAR(64) NOT NULL,
                document_ids JSONB NOT NULL,
                indexed_at TIMESTAMPTZ NOT NULL
            )
        """);
    }

    public Optional<IngestionState> find(String sourceKey) {

        String sql = """
            SELECT source_key, content_hash, document_ids, indexed_at
            FROM rag_ingestion_state
            WHERE source_key = ?
        """;

        List<IngestionState> results = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    List<String> documentIds;

                    try {
                        documentIds = objectMapper.readValue(
                                rs.getString("document_ids"),
                                new TypeReference<List<String>>() {}
                        );

                    } catch (JacksonException e) {
                        throw new IllegalStateException(
                                "Cannot deserialize document_ids for source: "
                                        + sourceKey,
                                e
                        );
                    }

                    return new IngestionState(
                            rs.getString("source_key"),
                            rs.getString("content_hash"),
                            documentIds,
                            rs.getTimestamp("indexed_at").toInstant()
                    );
                },
                sourceKey
        );

        return results.stream().findFirst();
    }

    public void save(
            String sourceKey,
            String hash,
            List<String> documentIds
    ) throws JacksonException {

        String json = objectMapper.writeValueAsString(documentIds);

        jdbcTemplate.update(
                """
                INSERT INTO rag_ingestion_state (
                    source_key,
                    content_hash,
                    document_ids,
                    indexed_at
                )
                VALUES (?, ?, CAST(? AS JSONB), ?)
                ON CONFLICT (source_key)
                DO UPDATE SET
                    content_hash = EXCLUDED.content_hash,
                    document_ids = EXCLUDED.document_ids,
                    indexed_at = EXCLUDED.indexed_at
                """,
                sourceKey,
                hash,
                json,
                Instant.now()
        );
    }

    public record IngestionState(
            String sourceKey,
            String contentHash,
            List<String> documentIds,
            Instant indexedAt
    ) {}
}
