package com.mamadou.scolaire.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Properties specific to Gestion Ecole.
 * <p>
 * Properties are configured in the {@code application.yml} file.
 * See {@link tech.jhipster.config.JHipsterProperties} for a good example.
 */
@ConfigurationProperties(prefix = "application", ignoreUnknownFields = false)
public class ApplicationProperties {

    private final Liquibase liquibase = new Liquibase();

    private final ComptesBackfill comptesBackfill = new ComptesBackfill();

    /**
     * Active le chiffrement des donnees sensibles deja presentes en base au demarrage.
     * Desactive dans les tests pour ne pas modifier les jeux de donnees.
     */
    private boolean encryptExistingData = true;

    // jhipster-needle-application-properties-property

    public Liquibase getLiquibase() {
        return liquibase;
    }

    public ComptesBackfill getComptesBackfill() {
        return comptesBackfill;
    }

    public boolean isEncryptExistingData() {
        return encryptExistingData;
    }

    public void setEncryptExistingData(boolean encryptExistingData) {
        this.encryptExistingData = encryptExistingData;
    }

    // jhipster-needle-application-properties-property-getter

    public static class Liquibase {

        private Boolean asyncStart = true;

        public Boolean getAsyncStart() {
            return asyncStart;
        }

        public void setAsyncStart(Boolean asyncStart) {
            this.asyncStart = asyncStart;
        }
    }

    public static class ComptesBackfill {

        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    // jhipster-needle-application-properties-property-class
}
