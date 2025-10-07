import java.util.Random;

/**
 * Random strategy - picks R/P/S uniformly at random.
 * External file: RandomStrategy.java
 */
public class RandomStrategy implements Strategy {
    private final Random rand = new Random();

    @Override
    public String getMove(String playerMove) {
        int n = rand.nextInt(3); // 0..2
        switch (n) {
            case 0: return "R";
            case 1: return "P";
            default: return "S";
        }
    }
}
