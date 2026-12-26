package server;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// lecture des champs du JSON simple envoye par les agents
final class JsonUtil {
    private JsonUtil() {
    }

    static String extraireString(String json, String cle) {
        return extraire(json, "\"" + cle + "\":\"([^\"]*)\"");
    }

    static int extraireInt(String json, String cle) {
        return Integer.parseInt(extraire(json, "\"" + cle + "\":(\\d+)"));
    }

    // renvoie la partie entre parentheses de l'expression reguliere
    private static String extraire(String json, String regex) {
        Matcher m = Pattern.compile(regex).matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("champ manquant dans " + json);
        }
        return m.group(1);
    }
}
