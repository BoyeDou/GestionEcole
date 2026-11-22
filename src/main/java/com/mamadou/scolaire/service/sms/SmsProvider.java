package com.mamadou.scolaire.service.sms;

/**
 * Passerelle d'envoi de SMS.
 */
public interface SmsProvider {
    void send(String telephone, String message);
}
