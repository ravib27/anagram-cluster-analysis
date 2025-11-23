package com.anagram.service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordExtractorTest {

    private final WordExtractor extractor = new WordExtractor();

    @Test
    void extractWordsFromLine_shouldExtractLowercaseAlphabeticWords() {
        assertEquals(
                List.of("hello", "world", "test"),
                extractor.extractWordsFromLine("Hello WORLD!! test123")
        );
    }

    @Test
    void extractWordsFromLines_shouldFlattenAllLines() {
        Stream<String> lines = Stream.of("Listen Silent", "evil live");
        assertEquals(
                List.of("listen", "silent", "evil", "live"),
                extractor.extractWordsFromLines(lines).toList()
        );
    }
}
