/*
 * Copyright 2026 OpenSea, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 */

package org.bitcoinj.base;

import org.bitcoinj.base.exceptions.AddressFormatException;
import org.junit.Test;

import java.util.Random;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Broader correctness coverage for {@link Base58}: known vectors from the Solana ecosystem
 * (a heavy real-world user of Base58), roundtrips across variable lengths and leading-zero
 * prefixes, single-character alphabet coverage, and non-ASCII input rejection. Complements
 * the existing parameterized decode/encode tests, which only hit a handful of short vectors.
 */
public class Base58ParityTest {

    @Test
    public void testDecodeEmptyString() {
        assertEquals(0, Base58.decode("").length);
    }

    @Test
    public void testEncodeEmptyArray() {
        assertEquals("", Base58.encode(new byte[0]));
    }

    @Test
    public void testAllLeadingOnesRoundtrip() {
        byte[] decoded = Base58.decode("11111111111111111111111111111111");
        assertEquals(32, decoded.length);
        for (byte b : decoded) assertEquals(0, b);
        assertEquals("11111111111111111111111111111111", Base58.encode(new byte[32]));
    }

    @Test
    public void testKnownSolanaAddressRoundtrip() {
        String address = "CvhyBLWDcNwMatkNvMYuHALvbG1NzYrGw32dGzREaQKc";
        byte[] decoded = Base58.decode(address);
        assertEquals(32, decoded.length);
        assertEquals(address, Base58.encode(decoded));
    }

    @Test
    public void testDecodeThrowsForInvalidCharacter() {
        try {
            Base58.decode("0OIl");
            fail("expected AddressFormatException");
        } catch (AddressFormatException.InvalidCharacter expected) {
            // ok
        }
    }

    @Test
    public void testDecodeThrowsForNonAscii() {
        String[] inputs = {"é", "abc😀def", "中"};
        for (String input : inputs) {
            try {
                Base58.decode(input);
                fail("expected AddressFormatException for input: " + input);
            } catch (AddressFormatException.InvalidCharacter expected) {
                // ok
            }
        }
    }

    @Test
    public void testSingleCharacterAlphabetRoundtrip() {
        String alphabet = new String(Base58.ALPHABET);
        for (int i = 0; i < alphabet.length(); i++) {
            String s = String.valueOf(alphabet.charAt(i));
            byte[] decoded = Base58.decode(s);
            // Single char "1" decodes to single zero byte; others to {i}.
            if (i == 0) {
                assertArrayEquals(new byte[1], decoded);
            } else {
                assertArrayEquals(new byte[]{(byte) i}, decoded);
            }
            assertEquals(s, Base58.encode(decoded));
        }
    }

    @Test
    public void testSingleByteRoundtrip() {
        for (int b = 0; b <= 255; b++) {
            byte[] input = {(byte) b};
            String encoded = Base58.encode(input);
            assertArrayEquals(input, Base58.decode(encoded));
        }
    }

    @Test
    public void testVariableLengthRoundtrip() {
        Random rng = new Random(99);
        for (int len = 1; len <= 64; len++) {
            for (int trial = 0; trial < 100; trial++) {
                byte[] bytes = new byte[len];
                rng.nextBytes(bytes);
                String encoded = Base58.encode(bytes);
                assertArrayEquals("len=" + len + " trial=" + trial, bytes, Base58.decode(encoded));
            }
        }
    }

    @Test
    public void testRandomAddressRoundtrip() {
        Random rng = new Random(42);
        for (int i = 0; i < 50_000; i++) {
            byte[] bytes = new byte[32];
            rng.nextBytes(bytes);
            String encoded = Base58.encode(bytes);
            assertArrayEquals(bytes, Base58.decode(encoded));
        }
    }

    @Test
    public void testPartialLeadingZerosRoundtrip() {
        Random rng = new Random(77);
        int[] lengths = {1, 3, 4, 5, 7, 16, 32};
        for (int numZeros = 0; numZeros <= 15; numZeros++) {
            for (int len : lengths) {
                if (numZeros >= len) continue;
                byte[] bytes = new byte[len];
                rng.nextBytes(bytes);
                for (int z = 0; z < numZeros; z++) bytes[z] = 0;
                String encoded = Base58.encode(bytes);
                assertArrayEquals("zeros=" + numZeros + " len=" + len,
                        bytes, Base58.decode(encoded));
            }
        }
    }

    @Test
    public void testKnownHelloWorldVectors() {
        // Preserved from prior test vectors, re-asserted here for symmetry with the parity suite.
        assertEquals("JxF12TrwUP45BMd", Base58.encode("Hello World".getBytes()));
        assertArrayEquals("Hello World".getBytes(), Base58.decode("JxF12TrwUP45BMd"));
    }
}
