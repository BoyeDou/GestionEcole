package com.mamadou.scolaire.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Relance automatique des impayes.
 *
 * <p>Desactivee par defaut ; activable par {@code douschool.relances.enabled}
 * et planifiable par {@code douschool.relances.cron}.</p>
 */
@Component
public class RelanceScheduler {

    private static final Logger LOG = LoggerFactory.getLogger(RelanceScheduler.class);

    private final RelanceService relanceService;

    @Value("${douschool.relances.enabled:false}")
    private boolean enabled;

    public RelanceScheduler(RelanceService relanceService) {
        this.relanceService = relanceService;
    }

    @Scheduled(cron = "${douschool.relances.cron:0 0 8 * * MON}")
    public void relancerImpayes() {
        if (!enabled) {
            LOG.debug("Relance automatique des impayes desactivee");
            return;
        }
        RelanceService.RelanceResult result = relanceService.relancerImpayes();
        LOG.info("Relance automatique des impayes : {} eleve(s), {} facture(s)", result.elevesNotifies(), result.facturesImpayees());
    }
}
