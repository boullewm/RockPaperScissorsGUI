import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * Main GUI frame for Rock Paper Scissors game.
 * This contains inner classes implementing LeastUsed, MostUsed, LastUsed strategies.
 *
 * Important: put images in src/images/rock.png, paper.png, scissors.png, quit.png
 */
public class RockPaperScissorsFrame extends JFrame {
    // GUI components
    private final JButton rockButton = new JButton();
    private final JButton paperButton = new JButton();
    private final JButton scissorsButton = new JButton();
    private final JButton quitButton = new JButton();

    private final JTextField playerWinsField = new JTextField("0", 5);
    private final JTextField computerWinsField = new JTextField("0", 5);
    private final JTextField tiesField = new JTextField("0", 5);

    private final JTextArea resultsArea = new JTextArea(12, 40);

    // Stats
    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    // Player symbol counts (for inner strategies)
    private int playerRockCount = 0;
    private int playerPaperCount = 0;
    private int playerScissorsCount = 0;

    // Last player move
    private String lastPlayerMove = null; // "R","P","S"

    // Strategies instances
    private final Strategy cheatStrategy = new Cheat();
    private final Strategy randomStrategy = new RandomStrategy();
    // inner strategies will be constructed in constructor because they need access to frame data

    private final Random globalRand = new Random();

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Build GUI
        setLayout(new BorderLayout(8, 8));
        add(buildControlPanel(), BorderLayout.NORTH);
        add(buildStatsAndResultsPanel(), BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null); // center
        setResizable(false);
    }

    /**
     * Build the panel with Rock/Paper/Scissors/Quitting buttons.
     */
    private JPanel buildControlPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Choose your move", TitledBorder.CENTER, TitledBorder.TOP));
        buttonPanel.setLayout(new FlowLayout());

        // Set icons (place images under src/images/)
        rockButton.setText("Rock");
        rockButton.setIcon(loadIcon("rock.png"));
        rockButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        rockButton.setHorizontalTextPosition(SwingConstants.CENTER);

        paperButton.setText("Paper");
        paperButton.setIcon(loadIcon("paper.png"));
        paperButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        paperButton.setHorizontalTextPosition(SwingConstants.CENTER);

        scissorsButton.setText("Scissors");
        scissorsButton.setIcon(loadIcon("scissors.png"));
        scissorsButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        scissorsButton.setHorizontalTextPosition(SwingConstants.CENTER);

        quitButton.setText("Quit");
        quitButton.setIcon(loadIcon("images/quit.png"));
        quitButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        quitButton.setHorizontalTextPosition(SwingConstants.CENTER);

        buttonPanel.add(rockButton);
        buttonPanel.add(paperButton);
        buttonPanel.add(scissorsButton);
        buttonPanel.add(quitButton);

        // Single action listener for R/P/S
        MoveButtonListener mbl = new MoveButtonListener();
        rockButton.addActionListener(mbl);
        paperButton.addActionListener(mbl);
        scissorsButton.addActionListener(mbl);
        quitButton.addActionListener(e -> System.exit(0));

        return buttonPanel;
    }

    /**
     * Load icon from resources. Returns null if not found.
     */
    /**
     * Load and scale an image icon from the given path to a smaller fixed size.
     */
    private ImageIcon loadIcon(String path) {
        int iconWidth = 64;   // Adjust as desired (e.g., 48, 64, 80)
        int iconHeight = 64;

        java.net.URL imgURL = getClass().getClassLoader().getResource(path);
        ImageIcon icon;

        if (imgURL != null) {
            icon = new ImageIcon(imgURL);
        } else {
            icon = new ImageIcon(path); // fallback if running from IntelliJ project folder
        }

        Image scaledImage = icon.getImage().getScaledInstance(iconWidth, iconHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }


    /**
     * Build stats panel and results area panel.
     */
    private JPanel buildStatsAndResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        // Stats panel
        JPanel statsPanel = new JPanel(new GridBagLayout());
        statsPanel.setBorder(BorderFactory.createTitledBorder("Stats"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.gridx = 0; gbc.gridy = 0;
        statsPanel.add(new JLabel("Player Wins:"), gbc);
        gbc.gridx = 1;
        playerWinsField.setEditable(false);
        statsPanel.add(playerWinsField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        statsPanel.add(new JLabel("Computer Wins:"), gbc);
        gbc.gridx = 1;
        computerWinsField.setEditable(false);
        statsPanel.add(computerWinsField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        statsPanel.add(new JLabel("Ties:"), gbc);
        gbc.gridx = 1;
        tiesField.setEditable(false);
        statsPanel.add(tiesField, gbc);

        // Results area
        resultsArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultsArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Results"));

        panel.add(statsPanel, BorderLayout.WEST);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Shared ActionListener for Rock/Paper/Scissors buttons.
     */
    private class MoveButtonListener implements ActionListener {
        // Create inner strategies here (they can access outer class fields)
        private final Strategy leastUsedStrategy = new LeastUsed();
        private final Strategy mostUsedStrategy = new MostUsed();
        private final Strategy lastUsedStrategy = new LastUsed();

        @Override
        public void actionPerformed(ActionEvent ae) {
            Object src = ae.getSource();
            String playerMove = null; // "R","P","S"

            if (src == rockButton) playerMove = "R";
            else if (src == paperButton) playerMove = "P";
            else if (src == scissorsButton) playerMove = "S";

            if (playerMove == null) return; // no move

            // Update counts and last move BEFORE the strategy selection? The specs require strategies use player move history.
            // Since the strategy selection depends on counts and last move, we interpret "counts" as counts up to and including previous rounds,
            // not including this current click. The problem statement is ambiguous; both ways are reasonable. Here we update counts AFTER choosing strategy,
            // because strategies should predict based on previous moves, not including the current one (playerMove).
            // So we postpone updating counts/lastPlayerMove until after strategy returns computerMove.

            // Select strategy by probability (1-100)
            int p = globalRand.nextInt(100) + 1;
            Strategy chosenStrategy;
            String stratName;

            if (p >= 1 && p <= 10) {
                chosenStrategy = cheatStrategy;
                stratName = "Cheat";
            } else if (p <= 30) {
                chosenStrategy = leastUsedStrategy;
                stratName = "Least Used";
            } else if (p <= 50) {
                chosenStrategy = mostUsedStrategy;
                stratName = "Most Used";
            } else if (p <= 70) {
                chosenStrategy = lastUsedStrategy;
                stratName = "Last Used";
            } else {
                chosenStrategy = randomStrategy;
                stratName = "Random";
            }

            // Get computer's move via strategy (pass playerMove so some strategies can use it)
            String computerMove = chosenStrategy.getMove(playerMove);

            // Determine result
            String resultLine = formatResultLine(playerMove, computerMove);

            // Append strategy name to display
            resultLine += " (Computer: " + stratName + ")";

            // Update stats and UI
            resultsArea.append(resultLine + "\n");
            resultsArea.setCaretPosition(resultsArea.getDocument().getLength());

            // Update counts AFTER using strategy (so strategies base decisions on earlier history)
            updatePlayerCounts(playerMove);
            lastPlayerMove = playerMove;

            // Update stat fields
            playerWinsField.setText(String.valueOf(playerWins));
            computerWinsField.setText(String.valueOf(computerWins));
            tiesField.setText(String.valueOf(ties));
        }

        /**
         * Format the result and update counters.
         */
        private String formatResultLine(String playerMove, String computerMove) {
            String playerFull = fullName(playerMove);
            String compFull = fullName(computerMove);

            String display;
            if (playerMove.equals(computerMove)) {
                ties++;
                display = playerFull + " ties " + compFull + " (Tie)";
            } else if (winsAgainst(playerMove, computerMove)) {
                playerWins++;
                display = playerFull + " beats " + compFull + " (Player wins)";
            } else {
                computerWins++;
                display = compFull + " beats " + playerFull + " (Computer wins)";
            }
            return display;
        }

        private String fullName(String code) {
            switch (code) {
                case "R": return "Rock";
                case "P": return "Paper";
                case "S": return "Scissors";
                default: return "Unknown";
            }
        }

        /**
         * Returns true if moveA beats moveB.
         */
        private boolean winsAgainst(String moveA, String moveB) {
            return (moveA.equals("R") && moveB.equals("S")) ||
                    (moveA.equals("P") && moveB.equals("R")) ||
                    (moveA.equals("S") && moveB.equals("P"));
        }

        /**
         * Update player choice counts (used by inner strategies).
         */
        private void updatePlayerCounts(String playerMove) {
            switch (playerMove) {
                case "R": playerRockCount++; break;
                case "P": playerPaperCount++; break;
                case "S": playerScissorsCount++; break;
            }
        }
    }

    // ------------------ Inner strategy classes ------------------

    /**
     * LeastUsed - pick the symbol that will beat the player's least-used symbol.
     * Implemented as inner class because it needs access to playerRockCount, etc.
     */
    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            // Find player's least used symbol among previous rounds
            int r = playerRockCount;
            int p = playerPaperCount;
            int s = playerScissorsCount;

            // If equal counts (e.g., at start), pick random
            if (r == p && p == s) {
                return randomStrategy.getMove(playerMove);
            }

            // find least used symbol
            if (r <= p && r <= s) {
                // player uses Rock least; choose Paper to beat Rock
                return "P";
            } else if (p <= r && p <= s) {
                // player uses Paper least; choose Scissors
                return "S";
            } else {
                // player uses Scissors least; choose Rock
                return "R";
            }
        }
    }

    /**
     * MostUsed - pick the symbol that will beat the player's most-used symbol.
     */
    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            int r = playerRockCount;
            int p = playerPaperCount;
            int s = playerScissorsCount;

            if (r == p && p == s) {
                return randomStrategy.getMove(playerMove);
            }

            if (r >= p && r >= s) {
                // player uses Rock most -> pick Paper
                return "P";
            } else if (p >= r && p >= s) {
                // player uses Paper most -> pick Scissors
                return "S";
            } else {
                // player uses Scissors most -> pick Rock
                return "R";
            }
        }
    }

    /**
     * LastUsed - use the symbol that the player used on the last round.
     * The spec says "Use the symbol that the player used on the last round."
     * We interpret this strategy as the computer choosing the same symbol the player used last time.
     * (You could alternatively interpret as pick symbol that beats last used - but following the spec literally.)
     *
     * NOTE: On the very first round lastPlayerMove will be null - in that case pick random.
     */
    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) {
                // no last move yet
                return randomStrategy.getMove(playerMove);
            }
            // Use same symbol as last used (this follows the "Last Used" description literally).
            return lastPlayerMove;
        }
    }

    // ----------------------------------------------------------------

}
