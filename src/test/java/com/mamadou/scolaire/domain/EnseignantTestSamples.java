package com.mamadou.scolaire.domain;

import java.time.LocalDate;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class EnseignantTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Enseignant getEnseignantSample1() {
        return new Enseignant()
            .id(1L)
            .matricule("matricule1")
            .prenom("prenom1")
            .nom("nom1")
            .datnaiss(LocalDate.of(1980, 1, 1))
            .cin("cin1")
            .specialite("specialite1");
    }

    public static Enseignant getEnseignantSample2() {
        return new Enseignant()
            .id(2L)
            .matricule("matricule2")
            .prenom("prenom2")
            .nom("nom2")
            .datnaiss(LocalDate.of(1985, 2, 2))
            .cin("cin2")
            .specialite("specialite2");
    }

    public static Enseignant getEnseignantRandomSampleGenerator() {
        return new Enseignant()
            .id(longCount.incrementAndGet())
            .matricule(UUID.randomUUID().toString())
            .prenom(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .datnaiss(LocalDate.now())
            .cin(UUID.randomUUID().toString())
            .specialite(UUID.randomUUID().toString());
    }
}
