package com.huumod.ai.rag.ingestion;

import com.fasterxml.jackson.databind.JsonNode;
import com.huumod.ai.rag.document.JsonTextFormatter;
import com.huumod.ai.rag.document.KnowledgeDocumentFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;

import java.util.stream.StreamSupport;

@Component
@RequiredArgsConstructor
public class ScenarioDocumentConverter {

    private final KnowledgeDocumentFactory factory;
    private final JsonTextFormatter formatter;

    public java.util.List<Document> convert(JsonNode root) {

        JsonNode scenarios = root.path("scenarios");

        return StreamSupport.stream(
                        scenarios.spliterator(), false
                )
                .map(scenario -> {

                    String id = scenario.path("id").asText();

                    String title = scenario.path("title").asText();

                    String content =
                            "Tình huống tư vấn: " + title + ". "
                                    + formatter.format(scenario);

                    return factory.create(
                            "buying_scenarios.json",
                            id,
                            "buying_scenario",
                            content,
                            java.util.Map.of(
                                    "scenario_id", id,
                                    "title", title
                            )
                    );
                })
                .toList();
    }
}