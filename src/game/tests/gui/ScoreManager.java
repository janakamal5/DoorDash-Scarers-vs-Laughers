package game.tests.gui;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreManager {
    private static final String SCORE_FILE = "scoreboard.txt";

    public static void saveScore(String winnerName, String team, int timeTaken, int score) {
        try (FileWriter fw = new FileWriter(SCORE_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
             
            out.println(winnerName + "," + team + "," + timeTaken + "," + score);
            
        } catch (IOException e) {
            System.err.println("Error saving score: " + e.getMessage());
        }
    }

    public static List<String> loadScores() {
        List<String> scores = new ArrayList<>();
        File file = new File(SCORE_FILE);
        
        if (!file.exists()) {
            return scores;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                scores.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error loading scoreboard data.");
        }
        return scores;
    }
}