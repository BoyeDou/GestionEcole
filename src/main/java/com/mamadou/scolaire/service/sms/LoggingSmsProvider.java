package com.mamadou.scolaire.service.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Passerelle de developpement : les SMS sont traces dans les journaux.
 */
@Component
@ConditionalOnProperty(name = "douschool.sms.provider", havingValue = "log", matchIfMissing = true)
public class LoggingSmsProvider implements SmsProvider {

    private static final Logger LOG = LoggerFactory.getLogger(LoggingSmsProvider.class);

    @Override
    public void send(String telephone, String message) {
        LOG.info("[SMS] destinataire={} message={}", telephone, message);
    }
}
