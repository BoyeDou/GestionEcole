package com.mamadou.scolaire.config;

import com.mamadou.scolaire.service.CompteBackfillService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Lance le rattrapage des comptes de connexion au demarrage.
 *
 * <p>La base de donnees de developpement est initialisee de maniere asynchrone par Liquibase.
 * Le rattrapage est donc retente quelques fois avant d'abandonner.</p>
 */
@Component
public class CompteBackfillRunner implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(CompteBackfillRunner.class);

    private static final int MAX_ATTEMPTS = 8;

    private static final long RETRY_DELAY_MS = 1500;

    private final CompteBackfillService compteBackfillService;

    private final ApplicationProperties applicationProperties;

    public CompteBackfillRunner(CompteBackfillService compteBackfillService, ApplicationProperties applicationProperties) {
        this.compteBackfillService = compteBackfillService;
        this.applicationProperties = applicationProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!applicationProperties.getComptesBackfill().isEnabled()) {
            return;
        }
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                compteBackfillService.backfill();
                return;
            } catch (Exception e) {
                LOG.warn("Rattrapage des comptes de connexion impossible (tentative {}/{}): {}", attempt, MAX_ATTEMPTS, e.getMessage());
                if (attempt < MAX_ATTEMPTS) {
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
        LOG.error("Rattrapage des comptes de connexion abandonne apres {} tentatives", MAX_ATTEMPTS);
    }
}
