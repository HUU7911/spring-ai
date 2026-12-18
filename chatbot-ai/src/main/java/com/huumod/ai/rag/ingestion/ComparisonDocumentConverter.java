package com.huumod.ai.rag.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.huumod.ai.rag.document.JsonTextFormatter;
import com.huumod.ai.rag.document.KnowledgeDocumentFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ComparisonDocumentConverter {

    private final KnowledgeDocumentFactory factory;
    private final JsonTextFormatter formatter;

    public List<Document> convert(JsonNode root) {

        List<Document> documents = new ArrayList<>();

        for (JsonNode comparison : root.path("comparisons")) {

            String a = comparison.path("a").asText();
            String b = comparison.path("b").asText();

            String id = a + "-vs-" + b;

            String content = "So sánh " + a + " và " + b + ". " + formatter.format(comparison);

            documents.add(factory
                    .create("model_comparisons.json", id,
                            "product_comparison", content,
                            Map.of("model_a", a, "model_b", b)));
        }

        for (JsonNode upgrade : root.path("upgrade_paths")) {

            String from = upgrade.path("from").asText();

            String id = "upgrade-" + from;

            String content = "Lộ trình nâng cấp từ " + from + ". " + formatter.format(upgrade);

            documents.add(factory
                    .create("model_comparisons.json", id,
                            "upgrade_path", content,
                            Map.of("from_model", from)));
        }

        return documents;
    }
}