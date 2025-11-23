package com.anagram.service;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ClusterBuilder {

    private final SignatureGenerator signatureGenerator;

    public ClusterBuilder(SignatureGenerator signatureGenerator) {
        this.signatureGenerator = signatureGenerator;
    }

    public SignatureGenerator signatureGenerator() {
        return signatureGenerator;
    }

    public Map<String, Set<String>> buildClusters(Stream<String> words, boolean parallel) {

        Stream<String> stream = parallel ? words.parallel() : words;

        if (parallel) {
            return stream.collect(
                    Collectors.groupingBy(
                            signatureGenerator::signatureOf,
                            ConcurrentHashMap::new,
                            Collectors.toCollection(LinkedHashSet::new)
                    )
            );
        } else {
            return stream.collect(
                    Collectors.groupingBy(
                            signatureGenerator::signatureOf,
                            LinkedHashMap::new,
                            Collectors.toCollection(LinkedHashSet::new)
                    )
            );
        }
    }
}
