package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EnseignantTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Enseignant getEnseignantSample1() {
        return new Enseignant().id(1L).specialite("specialite1").grade("grade1");
    }

    public static Enseignant getEnseignantSample2() {
        return new Enseignant().id(2L).specialite("specialite2").grade("grade2");
    }

    public static Enseignant getEnseignantRandomSampleGenerator() {
        return new Enseignant()
            .id(longCount.incrementAndGet())
            .specialite(UUID.randomUUID().toString())
            .grade(UUID.randomUUID().toString());
    }
}
