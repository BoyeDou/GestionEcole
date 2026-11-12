package com.mamadou.scolaire.security;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Convertit automatiquement les champs texte sensibles en valeurs chiffrees
 * (AES-256-GCM) lors de l'ecriture en base, et les dechiffre a la lecture.
 */
@Converter
public class StringCryptoConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        return EncryptionUtils.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return EncryptionUtils.decrypt(dbData);
    }
}
