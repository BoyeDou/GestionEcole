package com.mamadou.scolaire.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Chiffrement symetrique AES-256-GCM des donnees sensibles stockees en base.
 *
 * <p>La cle est lue dans la variable d'environnement {@code DOU_SCHOOL_ENCRYPTION_KEY}
 * (ou la propriete systeme {@code application.encryption-key}). La valeur doit etre
 * une cle de 32 octets encodee en Base64.</p>
 */
public final class EncryptionUtils {

    private static final String PREFIX = "ENC:";
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;

    /** Cle de developpement utilisee si aucune variable d'environnement n'est fournie. */
    private static final String DEFAULT_KEY = "q8P+mZQYndKtoh+n3AXOVHvA2xtDhgK/Lyph1HogiTk=";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static volatile SecretKey secretKey;

    private EncryptionUtils() {}

    public static boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX);
    }

    public static String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty() || isEncrypted(plainText)) {
            return plainText;
        }
        try {
            byte[] iv = new byte[IV_LENGTH];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            ByteBuffer buffer = ByteBuffer.allocate(iv.length + encrypted.length);
            buffer.put(iv);
            buffer.put(encrypted);
            return PREFIX + Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de chiffrer une donnee sensible", exception);
        }
    }

    public static String decrypt(String storedValue) {
        if (!isEncrypted(storedValue)) {
            return storedValue;
        }
        try {
            byte[] data = Base64.getDecoder().decode(storedValue.substring(PREFIX.length()));
            byte[] iv = Arrays.copyOfRange(data, 0, IV_LENGTH);
            byte[] encrypted = Arrays.copyOfRange(data, IV_LENGTH, data.length);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de dechiffrer une donnee sensible", exception);
        }
    }

    private static SecretKey key() {
        SecretKey current = secretKey;
        if (current != null) {
            return current;
        }
        synchronized (EncryptionUtils.class) {
            if (secretKey == null) {
                String configured = System.getenv("DOU_SCHOOL_ENCRYPTION_KEY");
                if (configured == null || configured.isBlank()) {
                    configured = System.getProperty("application.encryption-key");
                }
                if (configured == null || configured.isBlank()) {
                    configured = DEFAULT_KEY;
                }
                byte[] keyBytes = Base64.getDecoder().decode(configured.trim());
                if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
                    throw new IllegalStateException("La cle de chiffrement doit contenir 16, 24 ou 32 octets en Base64");
                }
                secretKey = new SecretKeySpec(keyBytes, "AES");
            }
            return secretKey;
        }
    }
}
