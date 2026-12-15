package shared.domain;

import java.util.concurrent.ThreadLocalRandom;

public class RandomDice implements Dice {
    @Override
    public int roll(int sides) {
        return ThreadLocalRandom.current().nextInt(1, sides + 1);
    }
}
