package com.mamadou.scolaire.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.mamadou.scolaire.IntegrationTest;
import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.repository.AuditEventRepository;
import com.zaxxer.hikari.HikariDataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Verifie que l'audit ne consomme pas une seconde connexion pendant une
 * transaction metier. Le pool est volontairement limite a deux connexions :
 * l'ancienne implementation (REQUIRES_NEW imbrique) se bloquait des que deux
 * transactions appelaient l'audit en meme temps.
 */
@IntegrationTest
@TestPropertySource(properties = { "spring.datasource.hikari.maximum-pool-size=2", "spring.datasource.hikari.minimum-idle=1" })
class AuditServiceIT {

    @Autowired
    private AuditService auditService;

    @Autowired
    private AuditEventRepository auditEventRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private HikariDataSource dataSource;

    @Test
    void ecrit_immediatement_hors_transaction() {
        String login = "audit-sync-" + System.nanoTime();

        auditService.recordAs(login, "TEST_SYNC", "TEST", 1, "hors transaction");

        Page<AuditEvent> evenements = auditEventRepository.search(login, "TEST_SYNC", "TEST", PageRequest.of(0, 10));
        assertThat(evenements.getTotalElements()).isEqualTo(1);
    }

    @Test
    void enregistre_les_audits_sous_concurrence_sans_saturer_le_pool() throws Exception {
        assertThat(dataSource.getMaximumPoolSize()).isEqualTo(2);

        String login = "audit-concurrent-" + System.nanoTime();
        int total = 10;
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
        ExecutorService executeur = Executors.newFixedThreadPool(total);

        try {
            List<Future<?>> travaux = new ArrayList<>();
            for (int index = 0; index < total; index++) {
                int valeur = index;
                travaux.add(
                    executeur.submit(() ->
                        transaction.executeWithoutResult(status -> {
                            dormir(50);
                            auditService.recordAs(login, "TEST_CONCURRENT", "TEST", valeur, "concurrence");
                        })
                    )
                );
            }
            for (Future<?> travail : travaux) {
                travail.get(10, TimeUnit.SECONDS);
            }
        } finally {
            executeur.shutdownNow();
        }

        auditService.flush();

        Page<AuditEvent> evenements = auditEventRepository.search(login, "TEST_CONCURRENT", "TEST", PageRequest.of(0, 50));
        assertThat(evenements.getTotalElements()).isEqualTo(total);
    }

    private static void dormir(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
