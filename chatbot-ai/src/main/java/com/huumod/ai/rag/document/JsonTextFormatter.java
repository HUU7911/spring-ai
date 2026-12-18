package com.huumod.ai.rag.document;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;

@Component
public class JsonTextFormatter {

    public String format(JsonNode node) {

        StringBuilder result = new StringBuilder();

        append(node, result, "");

        return result.toString().trim();
    }

    private void append(JsonNode node, StringBuilder result, String prefix) {

        if (node == null || node.isNull()) {
            return;
        }

        if (node.isObject()) {

            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();

            while (fields.hasNext()) {

                Map.Entry<String, JsonNode> field = fields.next();

                String key = field.getKey();

                if (key.equals("id") || key.equals("slug")) {
                    continue;
                }

                append(field.getValue(), result, prefix + key + ": ");
            }

            return;
        }

        if (node.isArray()) {

            for (JsonNode item : node) {
                append(item, result, prefix);
            }

            return;
        }

        result.append(prefix)
                .append(node.asText())
                .append(". ");
    }
}