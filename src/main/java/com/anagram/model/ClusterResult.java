package com.anagram.model;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Immutable result containing discovered clusters.
 */
public record ClusterResult(List<Set<String>> clusters, int largestClusterSize) {

    public ClusterResult {
        clusters = List.copyOf(clusters);
    }

    public int totalClusters() {
        return clusters.size();
    }

    @Override
    public List<Set<String>> clusters() {
        return Collections.unmodifiableList(clusters);
    }
}
