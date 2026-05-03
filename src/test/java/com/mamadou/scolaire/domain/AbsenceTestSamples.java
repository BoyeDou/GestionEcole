package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class AbsenceTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Absence getAbsenceSample1() {
        return new Absence().id(1L).motif("motif1").nbrheures(1);
    }

    public static Absence getAbsenceSample2() {
        return new Absence().id(2L).motif("motif2").nbrheures(2);
    }

    public static Absence getAbsenceRandomSampleGenerator() {
        return new Absence().id(longCount.incrementAndGet()).motif(UUID.randomUUID().toString()).nbrheures(intCount.incrementAndGet());
    }
}
