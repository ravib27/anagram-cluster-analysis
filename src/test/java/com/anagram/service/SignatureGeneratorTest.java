package com.anagram.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class SignatureGeneratorTest {

    private final SignatureGenerator sig = new SignatureGenerator();

    @Test
    void signatureOf_anagramsShouldMatch() {
        assertEquals(sig.signatureOf("listen"), sig.signatureOf("silent"));
        assertEquals(sig.signatureOf("evil"), sig.signatureOf("live"));
    }

    @Test
    void signatureOf_nonAnagramsShouldDiffer() {
        assertNotEquals(sig.signatureOf("evil"), sig.signatureOf("angel"));
        assertNotEquals(sig.signatureOf("table"), sig.signatureOf("tablet"));
    }
}
