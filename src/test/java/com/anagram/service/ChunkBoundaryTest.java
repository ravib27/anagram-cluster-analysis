package com.anagram.service;

import com.anagram.model.ClusterResult;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChunkBoundaryTest {

    @Test
    void chunkBoundariesShouldNotAffectClusterCorrectness() throws Exception {

        Path file = Files.createTempFile("chunk-test", ".txt");

        // Write exactly 500 + 1 + 500 lines to force 3 chunks of irregular sizes
        try (var writer = Files.newBufferedWriter(file)) {
            for (int i = 0; i < 500; i++)
                writer.write("listen silent enlist\n");

            writer.write("evil live veil vile\n"); // cross-boundary

            for (int i = 0; i < 500; i++)
                writer.write("angel glean lange\n");
        }

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService svc = new AnagramClusterService(extractor, builder);

        ClusterResult parallel = svc.analyzeFile(file, true);

        assertEquals(3, parallel.totalClusters());
        assertEquals(3, parallel.clusters().get(2).size());
    }
}
