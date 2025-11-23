package com.anagram.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClusterBuilderTest {

    private final SignatureGenerator sig = new SignatureGenerator();
    private final ClusterBuilder builder = new ClusterBuilder(sig);

    @Test
    void buildClusters_sequential_shouldGroupWordsCorrectly() {
        var clusters = builder.buildClusters(
                Stream.of("listen", "silent", "enlist"),
                false
        );

        assertEquals(1, clusters.size());
        assertTrue(clusters.values().iterator().next()
                .containsAll(Set.of("listen", "silent", "enlist")));
    }

    @Test
    void buildClusters_parallel_shouldMatchSequentialResults() {
        List<String> words = List.of(
                "listen", "silent", "enlist",
                "evil", "live", "veil", "vile"
        );

        var seq = builder.buildClusters(words.stream(), false);
        var par = builder.buildClusters(words.stream(), true);

        assertEquals(new HashSet<>(seq.values()), new HashSet<>(par.values()));
    }
}
