package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VerificationTokenServiceTest {

    private final VerificationTokenService service = new VerificationTokenService("secret-de-test", "https://douschool.example/");

    @Test
    void devraitSignerEtVerifierUnContenu() {
        String token = service.token("RECU|42");

        assertThat(service.verifier(token)).contains("RECU|42");
        assertThat(service.lien("RECU|42")).isEqualTo("https://douschool.example/verifier/" + token);
    }

    @Test
    void devraitRejeterUnJetonAltereOuInvalide() {
        String token = service.token("RECU|42");
        String altere = token.substring(0, token.length() - 1) + (token.endsWith("A") ? "B" : "A");

        assertThat(service.verifier(altere)).isEmpty();
        assertThat(service.verifier("invalide")).isEmpty();
        assertThat(service.verifier(null)).isEmpty();
        assertThat(service.verifier("")).isEmpty();
    }
}
