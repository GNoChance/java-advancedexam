package partie4;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidateurJeu {

    public static boolean pseudoValide(String pseudo) {
        return pseudo != null && pseudo.matches("^[a-zA-Z0-9_]{3,16}$");
    }

    public static Map<String, Integer> extraireScores(String texte) {
        Map<String, Integer> scores = new HashMap<>();
        Pattern pattern = Pattern.compile("(\\w+):(\\d+) points");
        Matcher matcher = pattern.matcher(texte);
        while (matcher.find()) {
            scores.put(matcher.group(1), Integer.parseInt(matcher.group(2)));
        }
        return scores;
    }

    public static String masquerNombres(String texte) {
        return texte.replaceAll("\\d+", "***");
    }
}
