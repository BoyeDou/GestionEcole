package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class RoleTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Role getRoleSample1() {
        return new Role().id(1L).nomrole("nomrole1");
    }

    public static Role getRoleSample2() {
        return new Role().id(2L).nomrole("nomrole2");
    }

    public static Role getRoleRandomSampleGenerator() {
        return new Role().id(longCount.incrementAndGet()).nomrole(UUID.randomUUID().toString());
    }
}
