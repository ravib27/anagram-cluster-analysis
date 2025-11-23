package com.anagram.service;

import com.anagram.model.ClusterResult;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParallelNoiseHeavyTest {

    @Test
    void parallelShouldHandleLargeNoisyInput() throws Exception {

        Path file = Files.createTempFile("noise-test", ".txt");

        List<String> anagrams = List.of("angel", "glean", "lange");

        try (var writer = Files.newBufferedWriter(file)) {
            for (int i = 0; i < 20000; i++) {
                writer.write(anagrams.get(i % 3) + " noise_" + i);
                writer.newLine();
            }
        }

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService svc = new AnagramClusterService(extractor, builder);

        ClusterResult result = svc.analyzeFile(file, true);

        assertEquals(1, result.totalClusters());
        assertEquals(3, result.clusters().get(0).size());
    }
}
