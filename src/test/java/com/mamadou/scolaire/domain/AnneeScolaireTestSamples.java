package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class AnneeScolaireTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static AnneeScolaire getAnneeScolaireSample1() {
        return new AnneeScolaire().id(1L).libelle("libelle1");
    }

    public static AnneeScolaire getAnneeScolaireSample2() {
        return new AnneeScolaire().id(2L).libelle("libelle2");
    }

    public static AnneeScolaire getAnneeScolaireRandomSampleGenerator() {
        return new AnneeScolaire().id(longCount.incrementAndGet()).libelle(UUID.randomUUID().toString());
    }
}
