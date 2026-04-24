/*
 * Copyright 2026 OpenSea, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 */

package org.bitcoinj.bench;

import org.bitcoinj.base.Base58;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * JMH comparison of the current {@link Base58} (batched 32-bit limb arithmetic) against the
 * prior byte-level divmod implementation (captured in {@link Base58Legacy}).
 *
 * <p>Inputs span realistic sizes: 20 bytes (P2PKH/P2SH hash), 32 bytes (Solana address / block
 * hash), 64 bytes (ed25519 signature). Each size has a fresh random payload and its encoded
 * form, so encode and decode benchmarks work on matching data.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
public class Base58Benchmark {

    @Param({"20", "32", "64"})
    public int size;

    private byte[] bytes;
    private String encoded;

    @Setup
    public void setup() {
        bytes = new byte[size];
        new Random(0xC0FFEE).nextBytes(bytes);
        encoded = Base58.encode(bytes);
    }

    @Benchmark
    public void encode_current(Blackhole bh) {
        bh.consume(Base58.encode(bytes));
    }

    @Benchmark
    public void encode_legacy(Blackhole bh) {
        bh.consume(Base58Legacy.encode(bytes));
    }

    @Benchmark
    public void decode_current(Blackhole bh) {
        bh.consume(Base58.decode(encoded));
    }

    @Benchmark
    public void decode_legacy(Blackhole bh) {
        bh.consume(Base58Legacy.decode(encoded));
    }
}
