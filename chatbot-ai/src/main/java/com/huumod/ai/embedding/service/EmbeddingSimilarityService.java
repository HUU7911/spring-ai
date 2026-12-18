package com.huumod.ai.embedding.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmbeddingSimilarityService {

    private final EmbeddingService embeddingService;

    public double cosineSimilarity(String textA, String textB) {

        float[] a = embeddingService.embed(textA);
        float[] b = embeddingService.embed(textB);

        if (a.length != b.length) {
            throw new IllegalArgumentException("Vector dimensions must be equal");
        }

        double dot = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {

            dot += a[i] * b[i];

            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}