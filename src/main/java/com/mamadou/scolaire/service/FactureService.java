package com.mamadou.scolaire.service;

import java.util.List;
import java.util.Optional;

/**
 * Factures scolaires proposees lors d'un paiement.
 *
 * <p>Les frais sont fixes : une inscription de 50 000 F et neuf mensualites de
 * 20 000 F d'octobre a juin.</p>
 */
public final class FactureService {

    public static final String INSCRIPTION = "INSCRIPTION";

    public static final double MONTANT_INSCRIPTION = 50_000d;

    public static final double MONTANT_MENSUALITE = 20_000d;

    public static final List<FactureDefinition> FACTURES = List.of(
        new FactureDefinition(INSCRIPTION, "Inscription", MONTANT_INSCRIPTION),
        new FactureDefinition("MENSUALITE_10", "Mensualité Octobre", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_11", "Mensualité Novembre", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_12", "Mensualité Décembre", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_01", "Mensualité Janvier", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_02", "Mensualité Février", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_03", "Mensualité Mars", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_04", "Mensualité Avril", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_05", "Mensualité Mai", MONTANT_MENSUALITE),
        new FactureDefinition("MENSUALITE_06", "Mensualité Juin", MONTANT_MENSUALITE)
    );

    private FactureService() {}

    public static Optional<FactureDefinition> trouver(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return FACTURES.stream()
            .filter(facture -> facture.code().equalsIgnoreCase(code))
            .findFirst();
    }

    public record FactureDefinition(String code, String libelle, double montant) {}
}
