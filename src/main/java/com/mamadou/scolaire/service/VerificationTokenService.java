package com.mamadou.scolaire.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Signe et verifie les liens de controle des documents (recus et bulletins).
 *
 * <p>Le contenu du lien est encode en Base64 URL puis signe avec HMAC-SHA256.
 * La cle est fournie par {@code douschool.verification.secret} et doit etre
 * differente en production.</p>
 */
@Service
public class VerificationTokenService {

    private static final String ALGORITHME = "HmacSHA256";

    private final byte[] cle;

    private final String baseUrl;

    public VerificationTokenService(
        @Value("${douschool.verification.secret:douschool-verification-dev-secret}") String secret,
        @Value("${douschool.verification.base-url:http://localhost:8080}") String baseUrl
    ) {
        this.cle = secret.getBytes(StandardCharsets.UTF_8);
        String url = baseUrl == null || baseUrl.isBlank() ? "http://localhost:8080" : baseUrl.trim();
        this.baseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public String lien(String contenu) {
        return baseUrl + "/verifier/" + token(contenu);
    }

    public String token(String contenu) {
        String charge = encoder(contenu.getBytes(StandardCharsets.UTF_8));
        return charge + "." + encoder(signer(charge.getBytes(StandardCharsets.UTF_8)));
    }

    public Optional<String> verifier(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parties = token.split("\\.");
        if (parties.length != 2) {
            return Optional.empty();
        }
        try {
            byte[] charge = decoder(parties[0]);
            byte[] signature = decoder(parties[1]);
            byte[] attendue = signer(parties[0].getBytes(StandardCharsets.UTF_8));
            if (!MessageDigest.isEqual(signature, attendue)) {
                return Optional.empty();
            }
            return Optional.of(new String(charge, StandardCharsets.UTF_8));
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private byte[] signer(byte[] contenu) {
        try {
            Mac mac = Mac.getInstance(ALGORITHME);
            mac.init(new SecretKeySpec(cle, ALGORITHME));
            return mac.doFinal(contenu);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de signer le lien de verification", exception);
        }
    }

    private String encoder(byte[] valeur) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(valeur);
    }

    private byte[] decoder(String valeur) {
        return Base64.getUrlDecoder().decode(valeur);
    }
}
