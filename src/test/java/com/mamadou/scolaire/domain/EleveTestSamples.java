package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EleveTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Eleve getEleveSample1() {
        return new Eleve().id(1L).matricule("matricule1").sexe("sexe1").adresse("adresse1");
    }

    public static Eleve getEleveSample2() {
        return new Eleve().id(2L).matricule("matricule2").sexe("sexe2").adresse("adresse2");
    }

    public static Eleve getEleveRandomSampleGenerator() {
        return new Eleve()
            .id(longCount.incrementAndGet())
            .matricule(UUID.randomUUID().toString())
            .sexe(UUID.randomUUID().toString())
            .adresse(UUID.randomUUID().toString());
    }
}
