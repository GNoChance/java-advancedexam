package partie4;

import partie2.Paire;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Rest(path = "/api/scores")
public class ScoreController {

    private static final String FICHIER_SCORES = "scores.csv";

    @Get(path = "/top")
    public String getTop(@QueryParam(name = "limit") int limit) {
        try {
            List<Paire<String, Integer>> scores = ScoreManager.charger(FICHIER_SCORES);
            return scores.stream()
                    .sorted(Comparator.comparingInt(Paire<String, Integer>::getSecond).reversed())
                    .limit(limit)
                    .map(p -> p.getFirst() + ":" + p.getSecond())
                    .collect(Collectors.joining(","));
        } catch (IOException e) {
            return "";
        }
    }

    @Post(path = "/add")
    public String add(ScoreDTO dto) {
        try {
            List<Paire<String, Integer>> scores;
            try {
                scores = ScoreManager.charger(FICHIER_SCORES);
            } catch (IOException e) {
                scores = new ArrayList<>();
            }
            scores.add(new Paire<>(dto.pseudo(), dto.score()));
            ScoreManager.sauvegarder(FICHIER_SCORES, scores);
            return "OK";
        } catch (IOException e) {
            return "ERREUR";
        }
    }
}
