package shared.domain;

/** Port des dés : les tests y branchent des résultats connus (1, 20, dégâts précis). */
public interface Dice {
    /** @return un entier entre 1 et sides inclus */
    int roll(int sides);
}
