package com.mamadou.scolaire.config;

import com.mamadou.scolaire.security.EncryptionUtils;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Chiffre les donnees sensibles deja presentes en base au demarrage de l'application.
 *
 * <p>L'operation est idempotente : les valeurs deja chiffrees (prefixe {@code ENC:})
 * et les mots de passe deja haches (prefixe {@code $2}) sont ignores.</p>
 */
@Component
@ConditionalOnProperty(name = "application.encrypt-existing-data", havingValue = "true", matchIfMissing = true)
public class SensitiveDataEncryptionRunner implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(SensitiveDataEncryptionRunner.class);

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public SensitiveDataEncryptionRunner(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        encryptColumn("eleve", "adresse");
        encryptColumn("enseignant", "cin");
        encryptColumn("absence", "motif");
        encryptColumn("utilisateur", "telephone");
        encryptColumn("paiement", "libelle");
        encryptColumn("paiement", "modepaiement");
        encryptColumn("bulletin", "appreciation");
        hashLegacyPasswords();
    }

    private void encryptColumn(String table, String column) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("select id as row_id, " + column + " as row_value from " + table);
        int updated = 0;
        for (Map<String, Object> row : rows) {
            Object raw = row.get("row_value");
            if (raw instanceof String value && !value.isBlank() && !EncryptionUtils.isEncrypted(value)) {
                jdbcTemplate.update(
                    "update " + table + " set " + column + " = ? where id = ?",
                    EncryptionUtils.encrypt(value),
                    row.get("row_id")
                );
                updated++;
            }
        }
        if (updated > 0) {
            LOG.info("{} valeur(s) sensible(s) chiffree(s) dans {}.{}", updated, table, column);
        }
    }

    private void hashLegacyPasswords() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("select id as row_id, motdepasse as row_value from utilisateur");
        int updated = 0;
        for (Map<String, Object> row : rows) {
            Object raw = row.get("row_value");
            if (raw instanceof String value && !value.isBlank() && !value.startsWith("$2")) {
                jdbcTemplate.update("update utilisateur set motdepasse = ? where id = ?", passwordEncoder.encode(value), row.get("row_id"));
                updated++;
            }
        }
        if (updated > 0) {
            LOG.info("{} mot(s) de passe legacy hache(s) avec BCrypt", updated);
        }
    }
}
