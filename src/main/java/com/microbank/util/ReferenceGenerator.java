package com.microbank.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Génère des références lisibles pour les comptes et les opérations.
 */
public class ReferenceGenerator {

    private static final AtomicLong COUNTER = new AtomicLong(System.currentTimeMillis() % 100000);

    private ReferenceGenerator() {}

    public static String nextAccountNumber() {
        return "CPT" + (100000 + (COUNTER.incrementAndGet() % 900000));
    }

    public static String nextOperationReference() {
        return "OP" + System.currentTimeMillis() + (COUNTER.incrementAndGet() % 1000);
    }
}
