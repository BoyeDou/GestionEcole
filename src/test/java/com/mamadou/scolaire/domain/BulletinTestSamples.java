package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class BulletinTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));
    private static final AtomicInteger intCount = new AtomicInteger(random.nextInt() + (2 * Short.MAX_VALUE));

    public static Bulletin getBulletinSample1() {
        return new Bulletin().id(1L).semestre(1).rang(1).appreciation("appreciation1");
    }

    public static Bulletin getBulletinSample2() {
        return new Bulletin().id(2L).semestre(2).rang(2).appreciation("appreciation2");
    }

    public static Bulletin getBulletinRandomSampleGenerator() {
        return new Bulletin()
            .id(longCount.incrementAndGet())
            .semestre(intCount.incrementAndGet())
            .rang(intCount.incrementAndGet())
            .appreciation(UUID.randomUUID().toString());
    }
}
