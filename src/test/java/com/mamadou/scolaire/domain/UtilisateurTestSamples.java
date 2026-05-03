package com.mamadou.scolaire.domain;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public class UtilisateurTestSamples {

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    public static Utilisateur getUtilisateurSample1() {
        return new Utilisateur().id(1L).prenom("prenom1").nom("nom1").email("email1").telephone("telephone1").motdepasse("motdepasse1");
    }

    public static Utilisateur getUtilisateurSample2() {
        return new Utilisateur().id(2L).prenom("prenom2").nom("nom2").email("email2").telephone("telephone2").motdepasse("motdepasse2");
    }

    public static Utilisateur getUtilisateurRandomSampleGenerator() {
        return new Utilisateur()
            .id(longCount.incrementAndGet())
            .prenom(UUID.randomUUID().toString())
            .nom(UUID.randomUUID().toString())
            .email(UUID.randomUUID().toString())
            .telephone(UUID.randomUUID().toString())
            .motdepasse(UUID.randomUUID().toString());
    }
}
