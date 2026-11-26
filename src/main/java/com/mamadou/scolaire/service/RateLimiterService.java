package com.mamadou.scolaire.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Limitation de debit en memoire (fenetre glissante).
 *
 * <p>Chaque cle correspond a un couple categorie/adresse IP. Le stockage est
 * local a l'instance : pour un deploiement multi-instances, utiliser Redis ou
 * un limiteur au niveau du reverse proxy.</p>
 */
@Service
public class RateLimiterService {

    private static final Logger LOG = LoggerFactory.getLogger(RateLimiterService.class);

    private static final Duration DUREE_NETTOYAGE = Duration.ofHours(1);

    private final Map<String, Fenetre> fenetres = new ConcurrentHashMap<>();

    public Resultat autoriser(String cle, int maximum, Duration fenetre) {
        return autoriser(cle, maximum, fenetre, Instant.now());
    }

    public Resultat autoriser(String cle, int maximum, Duration fenetre, Instant maintenant) {
        Fenetre valeur = fenetres.computeIfAbsent(cle, ignore -> new Fenetre());
        synchronized (valeur) {
            long seuil = maintenant.minus(fenetre).toEpochMilli();
            while (!valeur.occurrences.isEmpty() && valeur.occurrences.peekFirst() < seuil) {
                valeur.occurrences.removeFirst();
            }
            valeur.dernierAcces = maintenant;
            if (valeur.occurrences.size() >= maximum) {
                long plusAncienne = valeur.occurrences.peekFirst() == null ? maintenant.toEpochMilli() : valeur.occurrences.peekFirst();
                long attente = Math.max(1L, (plusAncienne + fenetre.toMillis() - maintenant.toEpochMilli() + 999L) / 1000L);
                return new Resultat(false, attente);
            }
            valeur.occurrences.addLast(maintenant.toEpochMilli());
            return new Resultat(true, 0L);
        }
    }

    @Scheduled(fixedDelay = 600000)
    public void nettoyer() {
        Instant limite = Instant.now().minus(DUREE_NETTOYAGE);
        int avant = fenetres.size();
        fenetres.entrySet().removeIf(entree -> entree.getValue().dernierAcces.isBefore(limite));
        if (avant != fenetres.size()) {
            LOG.debug("Rate limiter : {} fenetre(s) nettoyee(s)", avant - fenetres.size());
        }
    }

    public record Resultat(boolean autorise, long retryAfterSeconds) {}

    private static final class Fenetre {

        private final Deque<Long> occurrences = new ArrayDeque<>();

        private Instant dernierAcces = Instant.now();
    }
}
