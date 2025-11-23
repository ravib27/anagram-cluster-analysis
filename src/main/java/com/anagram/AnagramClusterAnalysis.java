package com.anagram;

import com.anagram.model.ClusterResult;
import com.anagram.service.AnagramClusterService;
import com.anagram.service.ClusterBuilder;
import com.anagram.service.SignatureGenerator;
import com.anagram.service.WordExtractor;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entry point for the Anagram Cluster Analysis application.
 * <p>
 * This class wires together the required services and triggers analysis
 * in parallel mode. Results are printed to stdout.
 */
public class AnagramClusterAnalysis {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.err.println("Usage: java com.anagram.AnagramClusterAnalysis <file>");
            System.exit(1);
        }

        Path file = Paths.get(args[0]);

        WordExtractor extractor = new WordExtractor();
        SignatureGenerator sig = new SignatureGenerator();
        ClusterBuilder builder = new ClusterBuilder(sig);
        AnagramClusterService svc = new AnagramClusterService(extractor, builder);

        ClusterResult result = svc.analyzeFile(file, true);

        System.out.println("Total clusters: " + result.totalClusters());
        int i = 1;

        for (var cluster : result.clusters())
            System.out.println("Cluster " + (i++) + ": " + cluster);

        System.out.println("Largest cluster size: " + result.largestClusterSize());
    }
}
