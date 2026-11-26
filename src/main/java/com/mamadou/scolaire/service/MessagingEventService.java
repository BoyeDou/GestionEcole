package com.mamadou.scolaire.service;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Diffuse les evenements de la messagerie aux navigateurs connectes via SSE.
 *
 * <p>Un utilisateur peut avoir plusieurs onglets ouverts : chaque abonnement est
 * conserve par login. Les evenements sont emis apres le commit de la transaction
 * pour qu'un rechargement cote client voie immediatement les donnees.</p>
 */
@Service
public class MessagingEventService {

    public static final String MESSAGE = "MESSAGE";

    public static final String CONVERSATION = "CONVERSATION";

    public static final String CONTACTS = "CONTACTS";

    private static final Logger LOG = LoggerFactory.getLogger(MessagingEventService.class);

    private static final long TIMEOUT = 30L * 60L * 1000L;

    private final Map<String, Set<SseEmitter>> abonnes = new ConcurrentHashMap<>();

    public SseEmitter subscribe(String login) {
        SseEmitter emitter = new SseEmitter(TIMEOUT);
        abonnes.computeIfAbsent(login, cle -> ConcurrentHashMap.newKeySet()).add(emitter);
        Runnable nettoyage = () -> retirer(login, emitter);
        emitter.onCompletion(nettoyage);
        emitter.onTimeout(nettoyage);
        emitter.onError(erreur -> nettoyage.run());
        try {
            emitter.send(SseEmitter.event().name("connected").data(Map.of("login", login)));
        } catch (IOException exception) {
            nettoyage.run();
        }
        return emitter;
    }

    public void publish(Collection<String> logins, String type, Object payload) {
        if (logins == null || logins.isEmpty()) {
            return;
        }
        Set<String> destinataires = Set.copyOf(logins);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        destinataires.forEach(login -> envoyer(login, type, payload));
                    }
                }
            );
        } else {
            destinataires.forEach(login -> envoyer(login, type, payload));
        }
    }

    public void publish(String login, String type, Object payload) {
        if (login == null) {
            return;
        }
        publish(List.of(login), type, payload);
    }

    /**
     * Maintient les connexions ouvertes a travers les proxys et nettoie les onglets fermes.
     */
    @Scheduled(fixedDelay = 20000)
    public void heartbeat() {
        abonnes.forEach((login, emitters) ->
            emitters.forEach(emitter -> {
                try {
                    synchronized (emitter) {
                        emitter.send(SseEmitter.event().comment("ping"));
                    }
                } catch (Exception exception) {
                    retirer(login, emitter);
                }
            })
        );
    }

    private void envoyer(String login, String type, Object payload) {
        Set<SseEmitter> emitters = abonnes.get(login);
        if (emitters == null || emitters.isEmpty()) {
            return;
        }
        for (SseEmitter emitter : emitters) {
            try {
                synchronized (emitter) {
                    emitter.send(SseEmitter.event().name(type).data(payload, MediaType.APPLICATION_JSON));
                }
            } catch (Exception exception) {
                LOG.debug("Connexion SSE perdue pour {}", login);
                retirer(login, emitter);
            }
        }
    }

    private void retirer(String login, SseEmitter emitter) {
        Set<SseEmitter> emitters = abonnes.get(login);
        if (emitters == null) {
            return;
        }
        emitters.remove(emitter);
        if (emitters.isEmpty()) {
            abonnes.remove(login, emitters);
        }
    }
}
