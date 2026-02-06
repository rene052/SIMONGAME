import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class SimonGame {

    //  Model (game data)
    private final List<Integer> pattern = new ArrayList<>();
    private int playerIndex = 0;
    private int score = 0;
    private boolean acceptingInput = false;

    //  Utilities
    private final Random random = new Random();
    private final ScoreManager scoreManager = new ScoreManager();
    private final SoundManager soundManager = new SoundManager();

    //  GUI
    private JFrame frame;
    private JButton[] buttons; // 0=Green,1=Red,2=Yellow,3=Blue
    private JLabel statusLabel;
    private JLabel scoreLabel;
    private JButton startButton;

    // Colors: normal + highlight
    private final Color[] normalColors = {
            new Color(0, 153, 0),     // green
            new Color(204, 0, 0),     // red
            new Color(204, 204, 0),   // yellow
            new Color(0, 102, 204)    // blue
    };

    private final Color[] highlightColors = {
            new Color(0, 255, 0),
            new Color(255, 0, 0),
            new Color(255, 255, 0),
            new Color(0, 170, 255)
    };

    //  Public API
    public void start() {
        buildUI();
        frame.setVisible(true);
    }

    //  UI Setup
    private void buildUI() {
        frame = new JFrame("Simon Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 620);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(10, 10));

        // Top panel (status + score)
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        statusLabel = new JLabel("Press START to begin", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        topPanel.add(statusLabel);
        topPanel.add(scoreLabel);

        // Center panel (4 buttons)
        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        buttons = new JButton[4];
        for (int i = 0; i < 4; i++) {
            JButton b = new JButton();
            b.setOpaque(true);
            b.setBorderPainted(false);
            b.setBackground(normalColors[i]);
            b.setFocusable(false);

            final int idx = i;
            b.addActionListener(e -> onColorPressed(idx));

            buttons[i] = b;
            grid.add(b);
        }

        // Bottom panel (start + top scores)
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        startButton = new JButton("START / RESTART");
        startButton.addActionListener(e -> newGame());

        JButton topScoresButton = new JButton("Show Top 10 Scores");
        topScoresButton.addActionListener(e -> showTopScores());

        bottomPanel.add(startButton);
        bottomPanel.add(topScoresButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(grid, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        setButtonsEnabled(false);
    }

    // ----- Game Flow -----
    private void newGame() {
        pattern.clear();
        playerIndex = 0;
        score = 0;
        updateScore();

        statusLabel.setText("Watch the pattern...");
        setButtonsEnabled(false);

        nextRound();
    }

    private void nextRound() {
        pattern.add(random.nextInt(4));
        playerIndex = 0;
        playPattern();
    }

    private void playPattern() {
        acceptingInput = false;
        setButtonsEnabled(false);
        statusLabel.setText("Watch the pattern...");

        final int[] step = {0};

        Timer timer = new Timer(600, null);
        timer.addActionListener(e -> {
            resetAllButtons();

            if (step[0] < pattern.size()) {
                int colorIndex = pattern.get(step[0]);

                highlightButton(colorIndex);
                soundManager.playSound(colorIndex);

                Timer offTimer = new Timer(250, ev -> resetButton(colorIndex));
                offTimer.setRepeats(false);
                offTimer.start();

                step[0]++;
            } else {
                timer.stop();
                resetAllButtons();

                statusLabel.setText("Your turn!");
                acceptingInput = true;
                setButtonsEnabled(true);
            }
        });

        timer.setInitialDelay(300);
        timer.start();
    }

    // ----- Player Input -----
    private void onColorPressed(int idx) {
        if (!acceptingInput) return;

        flashButton(idx);
        soundManager.playSound(idx);

        int expected = pattern.get(playerIndex);
        if (idx == expected) {
            playerIndex++;

            if (playerIndex == pattern.size()) {
                score++;
                updateScore();

                statusLabel.setText("Good! Next round...");
                setButtonsEnabled(false);

                Timer t = new Timer(700, e -> nextRound());
                t.setRepeats(false);
                t.start();
            }
        } else {
            soundManager.playErrorSound();
            gameOver();
        }
    }

    private void gameOver() {
        acceptingInput = false;
        setButtonsEnabled(false);

        statusLabel.setText("Game Over! Final Score: " + score);

        scoreManager.addScore(score);
        soundManager.playGameOverSound();

        String message = "Game Over!\nYour score: " + score +
                "\n\nTop Scores:\n" + scoreManager.topScoresAsText();

        JOptionPane.showMessageDialog(frame, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showTopScores() {
        JOptionPane.showMessageDialog(
                frame,
                scoreManager.topScoresAsText(),
                "Top 10 Scores",
                JOptionPane.INFORMATION_MESSAGE
        );
    }


    private void setButtonsEnabled(boolean enabled) {
        for (JButton b : buttons) b.setEnabled(enabled);
    }

    private void updateScore() {
        scoreLabel.setText("Score: " + score);
    }

    private void resetAllButtons() {
        for (int i = 0; i < 4; i++) resetButton(i);
    }

    private void resetButton(int i) {
        buttons[i].setBackground(normalColors[i]);
    }

    private void highlightButton(int i) {
        buttons[i].setBackground(highlightColors[i]);
    }

    private void flashButton(int i) {
        highlightButton(i);
        Timer offTimer = new Timer(120, e -> resetButton(i));
        offTimer.setRepeats(false);
        offTimer.start();
    }
}
