package com.anagram.service;

import com.anagram.model.ClusterResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * Orchestrates sequential and parallel analysis.
 */
public class AnagramClusterService {

    private static final int CHUNK = 500;
    private final WordExtractor extractor;
    private final ClusterBuilder builder;
    private final SignatureGenerator sig;

    public AnagramClusterService(WordExtractor extractor, ClusterBuilder builder) {
        this.extractor = extractor;
        this.builder = builder;
        this.sig = builder.signatureGenerator();
    }

    public ClusterResult analyzeFile(Path path, boolean parallel) {
        return parallel ? analyzeParallel(path) : analyzeSequential(path);
    }

    private ClusterResult analyzeSequential(Path path) {
        try (Stream<String> lines = Files.lines(path)) {
            var words = extractor.extractWordsFromLines(lines);
            var clusters = builder.buildClusters(words, false);
            return result(clusters);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private ClusterResult analyzeParallel(Path path) {

        ConcurrentHashMap<String, Set<String>> clusters = new ConcurrentHashMap<>();

        try (Stream<String> lines = Files.lines(path)) {

            List<List<String>> chunks = split(lines);

            try (ExecutorService exec = Executors.newVirtualThreadPerTaskExecutor()) {

                var tasks = chunks.stream().map(ch -> (Callable<Void>) () -> {
                    processChunk(ch, clusters);
                    return null;
                }).toList();

                exec.invokeAll(tasks);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return result(clusters);
    }

    private List<List<String>> split(Stream<String> lines) {
        List<List<String>> out = new ArrayList<>();
        List<String> buf = new ArrayList<>(CHUNK);

        lines.forEach(l -> {
            buf.add(l);
            if (buf.size() == CHUNK) {
                out.add(new ArrayList<>(buf));
                buf.clear();
            }
        });

        if (!buf.isEmpty()) out.add(buf);
        return out;
    }

    private void processChunk(List<String> chunk,
                              ConcurrentHashMap<String, Set<String>> clusters) {

        for (String line : chunk) {
            for (String word : extractor.extractWordsFromLine(line)) {

                String key = sig.signatureOf(word);

                clusters.computeIfAbsent(key,
                        k -> ConcurrentHashMap.newKeySet()).add(word);
            }
        }
    }

    private ClusterResult result(Map<String, Set<String>> clusters) {

        var valid = clusters.values().stream()
                .filter(s -> s.size() >= 3)
                .sorted((a, b) -> Integer.compare(b.size(), a.size()))
                .toList();

        int largest = valid.stream().mapToInt(Set::size).max().orElse(0);

        return new ClusterResult(valid, largest);
    }
}
