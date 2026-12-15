package hero.fixtures;

import shared.domain.Dice;

/** Dé truqué : rend les valeurs données, dans l'ordre. */
public class SequenceDice implements Dice {
    private final int[] values;
    private int next = 0;

    public SequenceDice(int... values) { this.values = values; }

    @Override
    public int roll(int sides) {
        if (next >= values.length) throw new IllegalStateException("Plus de résultats prévus");
        return values[next++];
    }
}
