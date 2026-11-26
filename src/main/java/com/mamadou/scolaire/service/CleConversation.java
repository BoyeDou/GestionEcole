package com.mamadou.scolaire.service;

import java.util.Locale;

/**
 * Construit les cles deterministes des conversations directes.
 *
 * <p>La cle est identique quel que soit l'utilisateur qui ouvre la conversation :
 * {@code DIRECT:a|b} avec les deux logins tries par ordre alphabetique.</p>
 */
public final class CleConversation {

    private CleConversation() {}

    public static String directe(String premier, String second) {
        String a = premier == null ? "" : premier.toLowerCase(Locale.ROOT);
        String b = second == null ? "" : second.toLowerCase(Locale.ROOT);
        return a.compareTo(b) <= 0 ? "DIRECT:" + a + "|" + b : "DIRECT:" + b + "|" + a;
    }
}
