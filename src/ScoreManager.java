import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScoreManager {

    private static final String FILE_NAME = "scores.txt";
    private static final int MAX_SCORES = 10;

    private final List<Integer> scores = new ArrayList<>();

    public ScoreManager() {
        loadScores();
    }

    public void addScore(int score) {
        scores.add(score);
        scores.sort(Collections.reverseOrder());

        if (scores.size() > MAX_SCORES) {
            scores.subList(MAX_SCORES, scores.size()).clear();
        }

        saveScores();
    }

    public String topScoresAsText() {
        if (scores.isEmpty()) return "No scores saved yet.";

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            sb.append(i + 1).append(") ").append(scores.get(i)).append("\n");
        }
        return sb.toString();
    }

    private void loadScores() {
        scores.clear();
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                try {
                    scores.add(Integer.parseInt(line.trim()));
                } catch (NumberFormatException ignored) { }
            }
            scores.sort(Collections.reverseOrder());
            if (scores.size() > MAX_SCORES) {
                scores.subList(MAX_SCORES, scores.size()).clear();
            }
        } catch (IOException ignored) {
        }
    }

    private void saveScores() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Integer s : scores) {
                pw.println(s);
            }
        } catch (IOException ignored) {
        }
    }
}
