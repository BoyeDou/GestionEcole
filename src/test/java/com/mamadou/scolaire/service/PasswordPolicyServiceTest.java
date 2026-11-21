package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mamadou.scolaire.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests unitaires de la politique de mot de passe.
 */
class PasswordPolicyServiceTest {

    private PasswordPolicyService passwordPolicyService;
    private User user;

    @BeforeEach
    void init() {
        passwordPolicyService = new PasswordPolicyService();
        user = new User();
        user.setLogin("direction");
        user.setFirstName("Aminata");
        user.setLastName("Diallo");
    }

    @Test
    void shouldAcceptCompliantPassword() {
        assertThatCode(() -> passwordPolicyService.validate("Soleil2026Bleu", user)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectPasswordShorterThanTwelveCharacters() {
        assertThatThrownBy(() -> passwordPolicyService.validate("Court123", user))
            .isInstanceOf(WeakPasswordException.class)
            .hasMessageContaining("12 caracteres");
    }

    @Test
    void shouldRejectPasswordWithoutDigit() {
        assertThatThrownBy(() -> passwordPolicyService.validate("SoleilBleuRouge", user)).isInstanceOf(WeakPasswordException.class);
    }

    @Test
    void shouldRejectPasswordWithoutLetter() {
        assertThatThrownBy(() -> passwordPolicyService.validate("123456789012", user)).isInstanceOf(WeakPasswordException.class);
    }

    @Test
    void shouldRejectCommonPassword() {
        assertThatThrownBy(() -> passwordPolicyService.validate("password123", user)).isInstanceOf(WeakPasswordException.class);
    }

    @Test
    void shouldRejectPasswordContainingLogin() {
        assertThatThrownBy(() -> passwordPolicyService.validate("Direction2026", user)).isInstanceOf(WeakPasswordException.class);
    }

    @Test
    void shouldRejectPasswordContainingLastName() {
        assertThatThrownBy(() -> passwordPolicyService.validate("Diallo2026Bleu", user)).isInstanceOf(WeakPasswordException.class);
    }
}
