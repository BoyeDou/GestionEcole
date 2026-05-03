package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class ClasseTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Classe getClasseSample1() {
        return new Classe().id(1L).nomclasse("nomclasse1").niveau("niveau1");
    }

    public static Classe getClasseSample2() {
        return new Classe().id(2L).nomclasse("nomclasse2").niveau("niveau2");
    }

    public static Classe getClasseRandomSampleGenerator() {
        return new Classe().id(longCount.incrementAndGet()).nomclasse(UUID.randomUUID().toString()).niveau(UUID.randomUUID().toString());
    }
}
