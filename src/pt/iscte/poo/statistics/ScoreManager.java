package pt.iscte.poo.statistics;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import pt.iscte.poo.gui.ImageGUI;

public class ScoreManager {
    private static final Path FILE = Paths.get("src/pt/iscte/poo/statistics/highscores.txt");

    private static class Score {
        String name;
        double timeSeconds;
        int moves;

        Score(String name, double timeSeconds, int moves) {
            this.name = name;
            this.timeSeconds = timeSeconds;
            this.moves = moves;
        }
    }

    public static void registerScore(String playerName, long elapsedMs, int totalMoves) {
        double seconds = elapsedMs / 1000.0;

        List<Score> scores = loadScores();
        scores.add(new Score(playerName, seconds, totalMoves));

        // ordenar isto por tempo, e se empatar pelos moves
        scores.sort(
                Comparator
                        .comparingDouble((Score s) -> s.timeSeconds)
                        .thenComparingInt(s -> s.moves)
        );

        if (scores.size() > 10) {
            scores = new ArrayList<>(scores.subList(0, 10));
        }

        saveScores(scores);
        showScores(scores);
    }

    private static List<Score> loadScores() {
        List<Score> list = new ArrayList<>();
        File f = FILE.toFile();

        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] parts = line.split(";");
                if (parts.length != 3) continue;

                String name = parts[0];
                double t = Double.parseDouble(parts[1]);
                int m = Integer.parseInt(parts[2]);

                list.add(new Score(name, t, m));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private static void saveScores(List<Score> scores) {
        File f = FILE.toFile();

        try (PrintWriter pw = new PrintWriter(new FileWriter(f))) {
            for (Score s : scores) {
                pw.println(s.name + ";" + s.timeSeconds + ";" + s.moves);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void showScores(List<Score> scores) {

        if (scores.isEmpty()) {
            ImageGUI.getInstance().showMessage("Highscores",
                    "Ainda não há qualquer recorde guardado!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===== RECORDES DO AQUÁRIO =====\n");
        sb.append("Rank | Jogador        | Tempo (s) | Moves\n");
        sb.append("-------------------------------------------\n");

        int rank = 1;

        for (Score s : scores) {
            sb.append(String.format(
                    Locale.US,
                    "%2d   | %-12s | %8.2f | %d\n",
                    rank++,
                    s.name,
                    s.timeSeconds,
                    s.moves
            ));
        }

        ImageGUI.getInstance().showMessage("Recordes do Aquário", sb.toString());
    }
}
