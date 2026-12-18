package com.huumod.ai.embedding.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Slf4j
@Component
@Profile("embedding-test")
@RequiredArgsConstructor
public class EmbeddingTestRunner implements CommandLineRunner {

    private final EmbeddingService embeddingService;

    @Override
    public void run(String... args) {

        String text = "iPhone 16 Pro sử dụng chip A18 Pro";

        float[] vector = embeddingService.embed(text);

        log.info("Text: {}", text);
        log.info("Vector dimensions: {}", vector.length);

        log.info("First 10 values: {}", Arrays.toString(Arrays.copyOf(vector, 10)));
    }
}