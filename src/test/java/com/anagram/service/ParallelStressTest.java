package com.anagram.service;

import com.anagram.model.ClusterResult;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParallelStressTest {

    @Test
    void parallelProcessingShouldHandleLargeSyntheticInput() throws Exception {

        // Generate a temporary large file with anagrams
        Path temp = Files.createTempFile("large-anagram-test", ".txt");

        List<String> baseWords = List.of("listen", "evil", "angel", "secure");
        List<String> anagrams = List.of(
                "silent", "enlist",
                "live", "veil", "vile",
                "glean", "lange",
                "rescue", "recuse"
        );

        // 10,000 lines mixing base words + random noise + anagrams
        try (var writer = Files.newBufferedWriter(temp)) {
            for (int i = 0; i < 10000; i++) {
                writer.write(baseWords.get(i % baseWords.size()) + " "
                        + anagrams.get(i % anagrams.size())
                        + " randomword" + i);
                writer.newLine();
            }
        }

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService svc = new AnagramClusterService(extractor, builder);

        ClusterResult sequential = svc.analyzeFile(temp, false);
        ClusterResult parallel = svc.analyzeFile(temp, true);

        assertEquals(sequential.totalClusters(), parallel.totalClusters());
        assertEquals(sequential.largestClusterSize(), parallel.largestClusterSize());
        assertEquals(
                new HashSet<>(sequential.clusters()),
                new HashSet<>(parallel.clusters())
        );
    }
}
