package com.mamadou.scolaire.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.security.EncryptionUtils;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifie que la migration des donnees sensibles existantes chiffre les champs
 * concernes et hache les mots de passe legacy, de facon idempotente.
 */
@IntegrationTest
class SensitiveDataEncryptionRunnerIT {

    private static final long LEGACY_USER_ID = 9_999_001L;
    private static final String PLAIN_TELEPHONE = "771234567";
    private static final String PLAIN_PASSWORD = "Passer123";

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void shouldEncryptExistingValuesAndHashLegacyPassword() {
        jdbcTemplate.update(
            "insert into utilisateur (id, prenom, nom, email, telephone, motdepasse) values (?, ?, ?, ?, ?, ?)",
            LEGACY_USER_ID,
            "Awa",
            "Diop",
            "awa.diop@example.com",
            PLAIN_TELEPHONE,
            PLAIN_PASSWORD
        );

        SensitiveDataEncryptionRunner runner = new SensitiveDataEncryptionRunner(jdbcTemplate, passwordEncoder);
        runner.run(null);

        Map<String, Object> migrated = readLegacyUser();
        String encryptedTelephone = (String) migrated.get("telephone");
        String hashedPassword = (String) migrated.get("motdepasse");

        assertThat(encryptedTelephone).startsWith("ENC:");
        assertThat(EncryptionUtils.decrypt(encryptedTelephone)).isEqualTo(PLAIN_TELEPHONE);
        assertThat(hashedPassword).startsWith("$2");
        assertThat(passwordEncoder.matches(PLAIN_PASSWORD, hashedPassword)).isTrue();

        // Deuxieme execution : aucune valeur ne doit etre chiffree ou hachee a nouveau.
        runner.run(null);
        Map<String, Object> replayed = readLegacyUser();
        assertThat(replayed.get("telephone")).isEqualTo(encryptedTelephone);
        assertThat(replayed.get("motdepasse")).isEqualTo(hashedPassword);
    }

    private Map<String, Object> readLegacyUser() {
        return jdbcTemplate.queryForMap(
            "select telephone as telephone, motdepasse as motdepasse from utilisateur where id = ?",
            LEGACY_USER_ID
        );
    }
}
