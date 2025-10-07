/**
 * Strategy interface for Rock-Paper-Scissors AI.
 * External file: Strategy.java
 */
public interface Strategy {
    /**
     * Given the player's last move (or current move), return the computer's move as:
     * "R" for Rock, "P" for Paper, "S" for Scissors.
     *
     * @param playerMove the player's move ("R","P","S") or null/"" if not applicable
     * @return computer move as "R","P","S"
     */
    String getMove(String playerMove);
}
