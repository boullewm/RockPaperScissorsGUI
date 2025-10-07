/**
 * Cheat strategy - returns the winning move against the player's move.
 * External file: Cheat.java
 */
public class Cheat implements Strategy {

    @Override
    public String getMove(String playerMove) {
        if (playerMove == null) return "R"; // fallback
        switch (playerMove) {
            case "R": return "P"; // paper covers rock
            case "P": return "S"; // scissors cut paper
            case "S": return "R"; // rock breaks scissors
            default: return "R";
        }
    }
}
