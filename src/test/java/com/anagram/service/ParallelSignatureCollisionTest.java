package com.anagram.service;

import com.anagram.model.ClusterResult;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParallelSignatureCollisionTest {

    @Test
    void parallelMergeShouldNeverLoseWords() throws Exception {

        Path file = Files.createTempFile("collision-test", ".txt");

        // All these words share the same signature ("eilnst")
        List<String> anagrams = List.of(
                "listen", "silent", "enlist", "tinsel", "inlets", "linest"
        );

        try (var writer = Files.newBufferedWriter(file)) {
            for (int i = 0; i < 5000; i++) {
                writer.write(anagrams.get(i % anagrams.size()));
                writer.newLine();
            }
        }

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService svc = new AnagramClusterService(extractor, builder);

        ClusterResult result = svc.analyzeFile(file, true);

        assertEquals(1, result.totalClusters());
        assertEquals(6, result.clusters().get(0).size()); // No duplicates lost
    }
}
