package com.portfolio.aidocumentassistant.embedding;

import com.portfolio.aidocumentassistant.rag.RetrievedChunk;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VectorStore {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedJdbcTemplate;

    public VectorStore(JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedJdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.namedJdbcTemplate = namedJdbcTemplate;
    }

    public void saveEmbedding(UUID chunkId, float[] embedding) {
        jdbcTemplate.update(
                "UPDATE document_chunk SET embedding = CAST(? AS vector) WHERE id = ?",
                VectorFormatter.format(embedding), chunkId);
    }

    public List<RetrievedChunk> search(
            UUID ownerId, List<UUID> documentIds, float[] queryEmbedding, int limit) {
        String documentFilter = documentIds == null || documentIds.isEmpty() ? "" : " AND d.id IN (:documentIds)";
        String sql = """
                SELECT dc.id, d.id AS document_id, d.filename, dc.chunk_index, dc.content,
                       1 - (dc.embedding <=> CAST(:embedding AS vector)) AS score
                FROM document_chunk dc
                JOIN document d ON d.id = dc.document_id
                WHERE d.owner_id = :ownerId AND dc.embedding IS NOT NULL
                """ + documentFilter + """
                ORDER BY dc.embedding <=> CAST(:embedding AS vector)
                LIMIT :limit
                """;

        MapSqlParameterSource parameters = new MapSqlParameterSource()
                .addValue("embedding", VectorFormatter.format(queryEmbedding))
                .addValue("ownerId", ownerId)
                .addValue("limit", limit);
        if (!documentFilter.isEmpty()) {
            parameters.addValue("documentIds", documentIds);
        }
        return namedJdbcTemplate.query(sql, parameters, this::mapRow);
    }

    private RetrievedChunk mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new RetrievedChunk(
                rs.getObject("id", UUID.class),
                rs.getObject("document_id", UUID.class),
                rs.getString("filename"),
                rs.getInt("chunk_index"),
                rs.getString("content"),
                rs.getDouble("score"));
    }
}
