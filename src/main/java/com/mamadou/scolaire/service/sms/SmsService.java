package com.mamadou.scolaire.service.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service d'envoi de SMS.
 *
 * <p>Desactive par defaut. Lorsqu'il est active, le numero est normalise au
 * format international avant d'etre transmis a la passerelle.</p>
 */
@Service
public class SmsService {

    private static final Logger LOG = LoggerFactory.getLogger(SmsService.class);

    private final SmsProvider provider;

    @Value("${douschool.sms.enabled:false}")
    private boolean enabled;

    public SmsService(SmsProvider provider) {
        this.provider = provider;
    }

    public void send(String telephone, String message) {
        if (!enabled) {
            LOG.debug("[SMS desactive] destinataire={} message={}", telephone, message);
            return;
        }
        String numero = normaliser(telephone);
        if (numero == null) {
            LOG.debug("Numero SMS ignore : {}", telephone);
            return;
        }
        try {
            provider.send(numero, message);
        } catch (RuntimeException exception) {
            LOG.warn("Impossible d'envoyer le SMS a {}", numero, exception);
        }
    }

    String normaliser(String telephone) {
        if (telephone == null || telephone.isBlank()) {
            return null;
        }
        String chiffres = telephone.replaceAll("\\D", "");
        if (chiffres.length() == 9) {
            return "+221" + chiffres;
        }
        if (chiffres.length() == 12 && chiffres.startsWith("221")) {
            return "+" + chiffres;
        }
        if (chiffres.length() == 14 && chiffres.startsWith("00221")) {
            return "+" + chiffres.substring(2);
        }
        if (chiffres.length() >= 8) {
            return "+" + chiffres;
        }
        return null;
    }
}
