package com.mamadou.scolaire.service;

import com.mamadou.scolaire.domain.AuditEvent;
import com.mamadou.scolaire.repository.AuditEventRepository;
import com.mamadou.scolaire.security.SecurityUtils;
import com.mamadou.scolaire.security.TenantContext;
import com.mamadou.scolaire.security.TenantIdentifierResolver;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Journalise les actions metier sensibles.
 *
 * <p>Le journal est volontairement tolerant : une erreur d'ecriture ne doit pas
 * faire echouer l'action metier elle-meme. Elle est tracee dans les journaux
 * techniques.</p>
 *
 * <p>Lorsqu'une transaction metier est active, l'evenement est mis en file et
 * ecrit par un thread dedie dans sa propre transaction. L'ancienne approche
 * ({@code REQUIRES_NEW} directement dans la transaction appelante) immobilisait
 * une connexion tout en en demandant une seconde : avec un pool de dix
 * connexions et une dizaine de requetes simultanees, le pool saturait et les
 * requetes expiraient au bout de trente secondes. Hors transaction, l'ecriture
 * reste immediate afin de conserver la semantique attendue par les appels
 * publics et les tests.</p>
 */
@Service
public class AuditService {

    private static final Logger LOG = LoggerFactory.getLogger(AuditService.class);
    private static final int MAX_DETAILS_LENGTH = 2000;
    private static final int QUEUE_CAPACITY = 5000;
    private static final long ENQUEUE_TIMEOUT_SECONDS = 2;
    private static final long FLUSH_TIMEOUT_SECONDS = 15;
    private static final long POLL_TIMEOUT_MILLIS = 500;

    private final AuditEventRepository auditEventRepository;
    private final TransactionTemplate requiresNew;
    private final BlockingQueue<AuditEvent> file = new ArrayBlockingQueue<>(QUEUE_CAPACITY);
    private final AtomicInteger enAttente = new AtomicInteger();
    private final ExecutorService writer;
    private volatile boolean actif = true;

    public AuditService(
        AuditEventRepository auditEventRepository,
        PlatformTransactionManager transactionManager,
        MeterRegistry meterRegistry
    ) {
        this.auditEventRepository = auditEventRepository;
        this.requiresNew = new TransactionTemplate(transactionManager);
        this.requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        Gauge.builder("douschool.audit.queue.size", enAttente, value -> value.get())
            .description("Nombre d'evenements d'audit en attente d'ecriture")
            .register(meterRegistry);
        this.writer = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "audit-writer");
            thread.setDaemon(true);
            return thread;
        });
        this.writer.submit(this::consommer);
    }

    public void record(String action, String entityType, Object entityId, String details) {
        recordAs(SecurityUtils.getCurrentUserLogin().orElse("system"), action, entityType, entityId, details);
    }

    public void recordAs(String login, String action, String entityType, Object entityId, String details) {
        AuditEvent event = construire(login, action, entityType, entityId, details);
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            mettreEnFile(event);
        } else {
            ecrire(event);
        }
    }

    /**
     * Attend que tous les evenements enfiles soient ecrits. Utile aux tests et
     * a l'arret graceful ; ne doit pas etre appele depuis une transaction.
     */
    public void flush() {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(FLUSH_TIMEOUT_SECONDS);
        while ((!file.isEmpty() || enAttente.get() > 0) && System.nanoTime() < limite) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        if (!file.isEmpty() || enAttente.get() > 0) {
            LOG.warn("Tous les evenements d'audit n'ont pas pu etre ecrits dans le delai imparti.");
        }
    }

    @PreDestroy
    public void arreter() {
        actif = false;
        writer.shutdown();
        try {
            if (!writer.awaitTermination(FLUSH_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                writer.shutdownNow();
                LOG.warn("Arret force du writer d'audit : certains evenements peuvent etre perdus.");
            }
        } catch (InterruptedException exception) {
            writer.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private AuditEvent construire(String login, String action, String entityType, Object entityId, String details) {
        AuditEvent event = new AuditEvent();
        event.setEventDate(Instant.now());
        event.setLogin(login);
        event.setAction(action);
        event.setEntityType(entityType);
        event.setEntityId(entityId == null ? null : entityId.toString());
        event.setDetails(truncate(details));
        event.setIpAddress(currentIpAddress());
        event.setEtablissementId(TenantContext.get().orElse(TenantIdentifierResolver.ETABLISSEMENT_PAR_DEFAUT));
        return event;
    }

    private void mettreEnFile(AuditEvent event) {
        enAttente.incrementAndGet();
        try {
            if (!file.offer(event, ENQUEUE_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                enAttente.decrementAndGet();
                LOG.error("File d'audit pleine : evenement {} {} perdu.", event.getAction(), event.getEntityType());
            }
        } catch (InterruptedException exception) {
            enAttente.decrementAndGet();
            Thread.currentThread().interrupt();
            LOG.warn("Mise en file de l'audit interrompue pour {} {}.", event.getAction(), event.getEntityType());
        }
    }

    private void consommer() {
        while (actif || !file.isEmpty()) {
            try {
                AuditEvent event = file.poll(POLL_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
                if (event != null) {
                    try {
                        ecrire(event);
                    } finally {
                        enAttente.decrementAndGet();
                    }
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void ecrire(AuditEvent event) {
        Optional<Long> precedent = TenantContext.get();
        TenantContext.set(event.getEtablissementId());
        try {
            requiresNew.executeWithoutResult(status -> auditEventRepository.save(event));
        } catch (RuntimeException exception) {
            LOG.warn(
                "Impossible d'enregistrer l'evenement d'audit {} {} {}",
                event.getAction(),
                event.getEntityType(),
                event.getEntityId(),
                exception
            );
        } finally {
            precedent.ifPresentOrElse(TenantContext::set, TenantContext::clear);
        }
    }

    private String truncate(String value) {
        if (value == null || value.length() <= MAX_DETAILS_LENGTH) {
            return value;
        }
        return value.substring(0, MAX_DETAILS_LENGTH);
    }

    private String currentIpAddress() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
