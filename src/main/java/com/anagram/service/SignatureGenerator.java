package com.anagram.service;

import java.util.Arrays;

/**
 * Generates sorted-character signatures for words.
 */
public class SignatureGenerator {

    public String signatureOf(String word) {
        if (word == null) return "";
        char[] a = word.toCharArray();
        Arrays.sort(a);
        return new String(a);
    }
}
