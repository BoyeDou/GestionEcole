package com.mamadou.scolaire.domain;

import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EleveTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Eleve getEleveSample1() {
        return new Eleve()
            .id(1L)
            .matricule("matricule1")
            .prenom("prenom1")
            .nom("nom1")
            .sexe("sexe1")
            .datnaiss(LocalDate.of(2000, 1, 1))
            .adresse("adresse1");
    }

    public static Eleve getEleveSample2() {
        return new Eleve()
            .id(2L)
            .matricule("matricule2")
            .prenom("prenom2")
            .nom("nom2")
            .sexe("sexe2")
            .datnaiss(LocalDate.of(2001, 2, 2))
            .adresse("adresse2");
    }

    public static Eleve getEleveRandomSampleGenerator() {
        return new Eleve()
            .id(longCount.incrementAndGet())
            .matricule(UUID.randomUUID().toString())
            .prenom(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .sexe(UUID.randomUUID().toString())
            .datnaiss(LocalDate.now())
            .adresse(UUID.randomUUID().toString());
    }
}
