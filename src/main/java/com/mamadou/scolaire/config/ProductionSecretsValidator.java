package com.mamadou.scolaire.config;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Refuse le demarrage en production si des secrets de developpement sont encore utilises.
 *
 * <p>Les valeurs par defaut du depot sont volontairement rejetees : mot de passe
 * PostgreSQL, secret JWT, cle AES et secret de verification des QR codes. L'URL
 * publique de verification doit egalement etre en HTTPS.</p>
 */
@Component
@Profile("prod")
public class ProductionSecretsValidator implements InitializingBean {

    static final String DEFAULT_JWT =
        "N2E2NjIxMDBiODI3ZDI3ZjQyMDgwOTU1ZjNkNzkxYjkxYTg1MTMyYWY0ODliZmI2MDY3YjRkNjAzN2U2OWI1ZmViZWNkNzliNWI5NWYwNWRmYmI3ZGYwODA4MTA3MzE1ZGIxYmQyNTViOTdlODg5ZGNlY2ZhNDZkOTU3NWYyNGY=";

    static final String DEFAULT_ENCRYPTION_KEY = "q8P+mZQYndKtoh+n3AXOVHvA2xtDhgK/Lyph1HogiTk=";

    static final String DEFAULT_VERIFICATION_SECRET = "douschool-verification-dev-secret";

    private final String datasourcePassword;

    private final String jwtSecret;

    private final String encryptionKey;

    private final String verificationSecret;

    private final String verificationBaseUrl;

    public ProductionSecretsValidator(
        @Value("${spring.datasource.password:}") String datasourcePassword,
        @Value("${jhipster.security.authentication.jwt.base64-secret:}") String jwtSecret,
        @Value("${DOU_SCHOOL_ENCRYPTION_KEY:}") String encryptionKey,
        @Value("${douschool.verification.secret:}") String verificationSecret,
        @Value("${douschool.verification.base-url:}") String verificationBaseUrl
    ) {
        this.datasourcePassword = datasourcePassword;
        this.jwtSecret = jwtSecret;
        this.encryptionKey = premierNonVide(
            System.getenv("DOU_SCHOOL_ENCRYPTION_KEY"),
            encryptionKey,
            System.getProperty("application.encryption-key")
        );
        this.verificationSecret = verificationSecret;
        this.verificationBaseUrl = verificationBaseUrl;
    }

    @Override
    public void afterPropertiesSet() {
        List<String> problemes = new ArrayList<>();
        if (faible(datasourcePassword, 12) || "GestionEcole".equals(datasourcePassword) || "ChangeMe".equals(datasourcePassword)) {
            problemes.add("SPRING_DATASOURCE_PASSWORD / POSTGRES_PASSWORD doit etre fort et different des valeurs d'exemple");
        }
        if (jwtSecret == null || jwtSecret.isBlank() || DEFAULT_JWT.equals(jwtSecret) || longueurDecodee(jwtSecret) < 64) {
            problemes.add("JHIPSTER_SECURITY_AUTHENTICATION_JWT_BASE64_SECRET doit etre une cle aleatoire d'au moins 64 octets");
        }
        if (
            encryptionKey == null ||
            encryptionKey.isBlank() ||
            DEFAULT_ENCRYPTION_KEY.equals(encryptionKey) ||
            longueurDecodee(encryptionKey) != 32
        ) {
            problemes.add("DOU_SCHOOL_ENCRYPTION_KEY doit etre une cle AES-256 aleatoire de 32 octets en Base64");
        }
        if (
            verificationSecret == null ||
            verificationSecret.isBlank() ||
            DEFAULT_VERIFICATION_SECRET.equals(verificationSecret) ||
            verificationSecret.length() < 32
        ) {
            problemes.add("VERIFICATION_SECRET doit etre une valeur aleatoire d'au moins 32 caracteres");
        }
        if (verificationBaseUrl == null || !verificationBaseUrl.startsWith("https://")) {
            problemes.add("PUBLIC_BASE_URL doit utiliser HTTPS en production");
        }
        if (!problemes.isEmpty()) {
            throw new IllegalStateException(
                "Configuration de production non securisee : " +
                    String.join(" ; ", problemes) +
                    ". Renseignez le fichier .env avant le demarrage."
            );
        }
    }

    private boolean faible(String valeur, int longueurMinimale) {
        return valeur == null || valeur.isBlank() || valeur.length() < longueurMinimale;
    }

    private int longueurDecodee(String valeur) {
        try {
            return Base64.getDecoder().decode(valeur).length;
        } catch (IllegalArgumentException exception) {
            return 0;
        }
    }

    private String premierNonVide(String... valeurs) {
        for (String valeur : valeurs) {
            if (valeur != null && !valeur.isBlank()) {
                return valeur;
            }
        }
        return "";
    }
}
