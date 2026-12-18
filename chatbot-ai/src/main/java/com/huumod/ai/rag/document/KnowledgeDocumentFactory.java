package com.huumod.ai.rag.document;

import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class KnowledgeDocumentFactory {

    public Document create(String source, String sourceId, String type, String content, Map<String, Object> attributes) {

        Map<String, Object> metadata = new LinkedHashMap<>(attributes);

        metadata.put("source", source);
        metadata.put("source_id", sourceId);
        metadata.put("type", type);

        String id = createId(source, sourceId, content);

        return new Document(id, content, metadata);
    }

    private String createId(String source, String sourceId, String content) {

        String value = source + "|" + sourceId + "|" + content;

        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8)).toString();
    }
}