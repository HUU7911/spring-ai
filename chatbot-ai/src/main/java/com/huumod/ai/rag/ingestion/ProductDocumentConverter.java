package com.huumod.ai.rag.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.huumod.ai.rag.document.JsonTextFormatter;
import com.huumod.ai.rag.document.KnowledgeDocumentFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProductDocumentConverter {

    private final KnowledgeDocumentFactory factory;
    private final JsonTextFormatter formatter;

    public List<Document> convert(JsonNode root) {

        JsonNode models = root.path("models");

        if (!models.isArray()) {
            throw new IllegalArgumentException("Invalid iphone_models.json");
        }

        return java.util.stream.StreamSupport.stream(models.spliterator(), false)
                .map(model -> {

                    String name = model.path("name").asText();

                    String slug = model.path("slug").asText();

                    String content = "Thông tin kỹ thuật sản phẩm " + name + ". " + formatter.format(model);

                    return factory.create(
                            "iphone_models.json", slug,
                            "product_spec", content,
                            Map.of(
                                    "model", name,
                                    "family", model.path("family").asText(""),
                                    "release_year", model.path("release_year").asInt(),
                                    "verification_status", "reference_only")
                    );
                }).toList();
    }
}