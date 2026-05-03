package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class MatiereTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Matiere getMatiereSample1() {
        return new Matiere().id(1L).nommatiere("nommatiere1").coefficient(1);
    }

    public static Matiere getMatiereSample2() {
        return new Matiere().id(2L).nommatiere("nommatiere2").coefficient(2);
    }

    public static Matiere getMatiereRandomSampleGenerator() {
        return new Matiere()
            .id(longCount.incrementAndGet())
            .nommatiere(UUID.randomUUID().toString())
            .coefficient(intCount.incrementAndGet());
    }
}
