package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class PaiementTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Paiement getPaiementSample1() {
        return new Paiement().id(1L).modepaiement("modepaiement1").libelle("libelle1");
    }

    public static Paiement getPaiementSample2() {
        return new Paiement().id(2L).modepaiement("modepaiement2").libelle("libelle2");
    }

    public static Paiement getPaiementRandomSampleGenerator() {
        return new Paiement()
            .id(longCount.incrementAndGet())
            .modepaiement(UUID.randomUUID().toString())
            .libelle(UUID.randomUUID().toString());
    }
}
