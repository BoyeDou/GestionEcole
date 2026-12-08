package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantContextTest {

    @AfterEach
    void nettoyer() {
        TenantContext.clear();
    }

    @Test
    void expose_letenement_courant() {
        TenantContext.set(42L);

        assertThat(TenantContext.get()).contains(42L);
        assertThat(TenantContext.require()).isEqualTo(42L);
    }

    @Test
    void require_echoue_sans_contexte() {
        assertThatThrownBy(TenantContext::require).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void clear_efface_le_contexte() {
        TenantContext.set(7L);

        TenantContext.clear();

        assertThat(TenantContext.get()).isEmpty();
    }
}
