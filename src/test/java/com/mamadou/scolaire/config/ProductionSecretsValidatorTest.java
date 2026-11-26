package com.mamadou.scolaire.config;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class ProductionSecretsValidatorTest {

    private static final String JWT_FORT = Base64.getEncoder().encodeToString(new byte[64]);

    private static final String CLE_AES_FORTE = Base64.getEncoder().encodeToString(new byte[32]);

    private static final String VERIFICATION_FORTE = "cle-de-verification-aleatoire-1234567890";

    @Test
    void devraitRefuserLesSecretsParDefaut() {
        ProductionSecretsValidator validateur = new ProductionSecretsValidator(
            "GestionEcole",
            ProductionSecretsValidator.DEFAULT_JWT,
            ProductionSecretsValidator.DEFAULT_ENCRYPTION_KEY,
            ProductionSecretsValidator.DEFAULT_VERIFICATION_SECRET,
            "http://localhost:8080"
        );

        assertThatThrownBy(validateur::afterPropertiesSet)
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Configuration de production non securisee");
    }

    @Test
    void devraitAccepterDesSecretsForts() {
        ProductionSecretsValidator validateur = new ProductionSecretsValidator(
            "MotDePassePostgres123!",
            JWT_FORT,
            CLE_AES_FORTE,
            VERIFICATION_FORTE,
            "https://douschool.example.com"
        );

        assertThatCode(validateur::afterPropertiesSet).doesNotThrowAnyException();
    }
}
