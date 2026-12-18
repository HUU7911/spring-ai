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
public class FaqPolicyDocumentConverter {

    private final KnowledgeDocumentFactory factory;
    private final JsonTextFormatter formatter;

    public List<Document> convert(JsonNode root) {

        List<Document> documents = new ArrayList<>();

        // FAQ
        for (JsonNode faq : root.path("faq")) {

            String id = faq.path("id").asText();

            StringBuilder content = new StringBuilder();

            content.append("Câu hỏi thường gặp. ");

            for (JsonNode question : faq.path("questions")) {
                content.append("Câu hỏi: ")
                        .append(question.asText())
                        .append(". ");
            }

            content.append("Trả lời: ").append(faq.path("answer").asText());

            boolean requiresConfirmation = faq.path("requires_human_confirmation").asBoolean(true);

            boolean hasPlaceholder = content.toString().contains("{{");

            documents.add(factory
                    .create("faq_policies.json", id,
                            "faq", content.toString(),
                            Map.of(
                                    "category", faq.path("category").asText(""),
                                    "requires_human_confirmation", requiresConfirmation,
                                    "has_placeholder", hasPlaceholder,
                                    "verified", !requiresConfirmation && !hasPlaceholder))
            );
        }

        // Policies
        JsonNode policies = root.path("policies");

        policies.fields().forEachRemaining(entry -> {

            String policyName = entry.getKey();

            String content = "Chính sách cửa hàng: " + policyName + ". " + formatter.format(entry.getValue());

            documents.add(factory
                    .create("faq_policies.json", policyName,
                            "policy", content,
                            Map.of(
                                    "category", policyName,
                                    "verified", false,
                                    "requires_human_confirmation", true))
            );
        });

        return documents;
    }
}