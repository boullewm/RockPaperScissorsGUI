import javax.swing.SwingUtilities;

/**
 * Runner to start the Rock Paper Scissors GUI.
 */
public class RockPaperScissorsRunner {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RockPaperScissorsFrame frame = new RockPaperScissorsFrame();
            frame.setVisible(true);
        });
    }
}
