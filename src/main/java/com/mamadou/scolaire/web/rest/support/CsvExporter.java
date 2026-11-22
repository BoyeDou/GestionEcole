package com.mamadou.scolaire.web.rest.support;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Petites fonctions d'export CSV.
 *
 * <p>Le separateur point-virgule est choisi pour l'ouverture directe dans un
 * tableur configure en francais. Les valeurs sont echappees lorsque necessaire.</p>
 */
public final class CsvExporter {

    private CsvExporter() {}

    public static String line(Object... values) {
        return Arrays.stream(values).map(CsvExporter::cell).collect(Collectors.joining(";"));
    }

    private static String cell(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        if (text.contains(";") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
