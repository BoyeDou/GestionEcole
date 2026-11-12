package com.mamadou.scolaire.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EncryptionUtilsTest {

    @Test
    void shouldEncryptAndDecryptValue() {
        String plainText = "12 rue de la Paix, Dakar";

        String encrypted = EncryptionUtils.encrypt(plainText);

        assertThat(encrypted).startsWith("ENC:").isNotEqualTo(plainText);
        assertThat(EncryptionUtils.decrypt(encrypted)).isEqualTo(plainText);
    }

    @Test
    void shouldProduceDifferentCipherTextsForSameValue() {
        String plainText = "123456789";

        assertThat(EncryptionUtils.encrypt(plainText)).isNotEqualTo(EncryptionUtils.encrypt(plainText));
    }

    @Test
    void shouldNotEncryptTwice() {
        String encrypted = EncryptionUtils.encrypt("secret");

        assertThat(EncryptionUtils.encrypt(encrypted)).isEqualTo(encrypted);
    }

    @Test
    void shouldLeaveNullOrPlainValueUntouchedOnDecrypt() {
        assertThat(EncryptionUtils.decrypt(null)).isNull();
        assertThat(EncryptionUtils.decrypt("")).isEmpty();
        assertThat(EncryptionUtils.decrypt("valeur non chiffree")).isEqualTo("valeur non chiffree");
    }

    @Test
    void converterShouldStoreEncryptedAndReadPlainValue() {
        StringCryptoConverter converter = new StringCryptoConverter();
        String plainText = "CIN-001234";

        String stored = converter.convertToDatabaseColumn(plainText);

        assertThat(stored).startsWith("ENC:");
        assertThat(converter.convertToEntityAttribute(stored)).isEqualTo(plainText);
    }
}
