package shared.domain;

/** Notation « 2d4 + 2 » : count dés à sides faces, plus un bonus fixe. */
public record DiceExpression(int count, int sides, int bonus) {
    public DiceExpression {
        if (count < 1 || sides < 2) throw new IllegalArgumentException("Expression de dés invalide");
    }

    public static DiceExpression of(int count, int sides) { return new DiceExpression(count, sides, 0); }

    public int roll(Dice dice) {
        int total = bonus;
        for (int i = 0; i < count; i++) total += dice.roll(sides);
        return total;
    }

    public DiceExpression plus(int extraBonus) { return new DiceExpression(count, sides, bonus + extraBonus); }

    /** Coup critique : le nombre de dés est doublé, pas le bonus fixe. */
    public DiceExpression doubled() { return new DiceExpression(count * 2, sides, bonus); }

    @Override
    public String toString() {
        String base = count + "d" + sides;
        if (bonus > 0) return base + " + " + bonus;
        if (bonus < 0) return base + " - " + (-bonus);
        return base;
    }
}
