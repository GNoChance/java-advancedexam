package partie4;

import partie2.Paire;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ScoreManager {

    public static void sauvegarder(String fichier, List<Paire<String, Integer>> scores) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fichier))) {
            for (Paire<String, Integer> score : scores) {
                writer.write(score.getFirst() + "," + score.getSecond() + "\n");
            }
        }
    }

    public static List<Paire<String, Integer>> charger(String fichier) throws IOException {
        List<Paire<String, Integer>> scores = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                String[] parts = ligne.split(",");
                if (parts.length != 2) continue;
                try {
                    String pseudo = parts[0].trim();
                    int score = Integer.parseInt(parts[1].trim());
                    scores.add(new Paire<>(pseudo, score));
                } catch (NumberFormatException e) {
                }
            }
        }
        return scores;
    }
}
