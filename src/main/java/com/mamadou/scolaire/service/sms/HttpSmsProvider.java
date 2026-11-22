package com.mamadou.scolaire.service.sms;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Passerelle HTTP generique.
 *
 * <p>Le corps envoye est un JSON {@code { "to": ..., "message": ..., "sender": ... }}.
 * Il peut etre adapte a un fournisseur comme Orange SMS API, Twilio ou une
 * passerelle locale en modifiant l'URL et le jeton.</p>
 */
@Component
@ConditionalOnProperty(name = "douschool.sms.provider", havingValue = "http")
public class HttpSmsProvider implements SmsProvider {

    private static final Logger LOG = LoggerFactory.getLogger(HttpSmsProvider.class);

    private final RestClient restClient;

    @Value("${douschool.sms.api-url:}")
    private String apiUrl;

    @Value("${douschool.sms.api-token:}")
    private String apiToken;

    @Value("${douschool.sms.sender:DOU_SCHOOL}")
    private String sender;

    public HttpSmsProvider() {
        this.restClient = RestClient.builder().build();
    }

    @Override
    public void send(String telephone, String message) {
        if (apiUrl == null || apiUrl.isBlank()) {
            throw new IllegalStateException("douschool.sms.api-url n'est pas configuree");
        }
        restClient
            .post()
            .uri(apiUrl)
            .headers(headers -> {
                if (apiToken != null && !apiToken.isBlank()) {
                    headers.setBearerAuth(apiToken);
                }
            })
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("to", telephone, "message", message, "sender", sender))
            .retrieve()
            .toBodilessEntity();
        LOG.debug("SMS envoye a {}", telephone);
    }
}
