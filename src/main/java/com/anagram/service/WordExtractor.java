package com.anagram.service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Extracts lowercase alphabetic words from text lines.
 */
public class WordExtractor {

    private static final Pattern DELIM = Pattern.compile("[^A-Za-z]+");

    public List<String> extractWordsFromLine(String line) {
        if (line == null || line.isEmpty()) return List.of();

        return Arrays.stream(DELIM.split(line))
                .filter(s -> !s.isEmpty())
                .map(String::toLowerCase)
                .toList();
    }

    public Stream<String> extractWordsFromLines(Stream<String> lines) {
        return lines.flatMap(l -> extractWordsFromLine(l).stream());
    }
}
