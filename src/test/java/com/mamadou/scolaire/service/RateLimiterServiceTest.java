package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RateLimiterServiceTest {

    private final RateLimiterService service = new RateLimiterService();

    @Test
    void devraitLimiterSurUneFenetreGlissante() {
        Instant debut = Instant.parse("2026-01-01T00:00:00Z");
        Duration fenetre = Duration.ofMinutes(1);

        assertThat(service.autoriser("ip-test", 2, fenetre, debut).autorise()).isTrue();
        assertThat(service.autoriser("ip-test", 2, fenetre, debut.plusSeconds(10)).autorise()).isTrue();

        RateLimiterService.Resultat refuse = service.autoriser("ip-test", 2, fenetre, debut.plusSeconds(20));
        assertThat(refuse.autorise()).isFalse();
        assertThat(refuse.retryAfterSeconds()).isPositive();

        assertThat(service.autoriser("ip-test", 2, fenetre, debut.plusSeconds(61)).autorise()).isTrue();
    }

    @Test
    void devraitIsolerLesCles() {
        Instant maintenant = Instant.parse("2026-01-01T00:00:00Z");
        Duration fenetre = Duration.ofMinutes(1);

        assertThat(service.autoriser("ip-a", 1, fenetre, maintenant).autorise()).isTrue();
        assertThat(service.autoriser("ip-a", 1, fenetre, maintenant).autorise()).isFalse();
        assertThat(service.autoriser("ip-b", 1, fenetre, maintenant).autorise()).isTrue();
    }
}
