package com.mamadou.scolaire.service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Genere les matricules des eleves et des enseignants.
 *
 * <p>Format : prefixe ({@code E} pour un eleve, {@code P} pour un enseignant),
 * initiales du prenom et du nom, puis la date de naissance au format {@code jjmmaa}.</p>
 *
 * <p>Exemple : Doudou Sene ne le 12/12/1992 donne {@code EDS121292}.</p>
 */
public final class MatriculeGenerator {

    public static final String PREFIX_ELEVE = "E";
    public static final String PREFIX_ENSEIGNANT = "P";

    private static final DateTimeFormatter BIRTH_DATE_FORMAT = DateTimeFormatter.ofPattern("ddMMyy");

    private MatriculeGenerator() {}

    public static String forEleve(String prenom, String nom, LocalDate datnaiss) {
        return generate(PREFIX_ELEVE, prenom, nom, datnaiss);
    }

    public static String forEnseignant(String prenom, String nom, LocalDate datnaiss) {
        return generate(PREFIX_ENSEIGNANT, prenom, nom, datnaiss);
    }

    /**
     * Construit le matricule a partir du prefixe, des initiales et de la date de naissance.
     *
     * @return le matricule, ou {@code null} si l'un des elements necessaires est absent.
     */
    public static String generate(String prefix, String prenom, String nom, LocalDate datnaiss) {
        if (prefix == null || prenom == null || nom == null || datnaiss == null) {
            return null;
        }
        String initiales = initiales(prenom, nom);
        if (initiales.isEmpty()) {
            return null;
        }
        return prefix.toUpperCase(Locale.ROOT) + initiales + datnaiss.format(BIRTH_DATE_FORMAT);
    }

    /**
     * Retourne l'initiale du premier mot du prenom suivie de l'initiale du premier mot du nom,
     * sans accents ni caracteres speciaux.
     */
    public static String initiales(String prenom, String nom) {
        String prenomNormalise = normaliser(prenom);
        String nomNormalise = normaliser(nom);
        if (prenomNormalise.isEmpty() || nomNormalise.isEmpty()) {
            return "";
        }
        return prenomNormalise.substring(0, 1) + nomNormalise.substring(0, 1);
    }

    private static String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        String sansAccents = Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String[] mots = sansAccents.split("[^A-Za-z]+");
        StringBuilder lettres = new StringBuilder();
        for (String mot : mots) {
            if (!mot.isEmpty()) {
                lettres.append(mot);
            }
        }
        return lettres.toString().toUpperCase(Locale.ROOT);
    }
}
