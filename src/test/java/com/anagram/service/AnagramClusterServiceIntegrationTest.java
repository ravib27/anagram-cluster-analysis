package com.anagram.service;

import com.anagram.model.ClusterResult;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AnagramClusterServiceIntegrationTest {

    @Test
    void sequentialAndParallelResultsShouldMatch() throws Exception {

        Path path = Paths.get(
                getClass().getClassLoader().getResource("sample-input.txt").toURI()
        );

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService service =
                new AnagramClusterService(extractor, builder);

        ClusterResult sequential = service.analyzeFile(path, false);
        ClusterResult parallel = service.analyzeFile(path, true);

        assertEquals(sequential.totalClusters(), parallel.totalClusters());
        assertEquals(sequential.largestClusterSize(), parallel.largestClusterSize());
        assertEquals(
                new HashSet<>(sequential.clusters()),
                new HashSet<>(parallel.clusters())
        );
    }
}
