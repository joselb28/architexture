package hero.application;

import java.util.List;
import java.util.Map;

/** Fiche complète d'un héros (H3) ; renvoyée aussi par H7, H8 et H10. */
public record HeroSheetOutput(String id, String playerId, String name, String species, String heroClass,
                              int level, int experience, Map<String, AbilityOutput> abilities,
                              HitPointsOutput hitPoints, EquipmentRef weapon, EquipmentRef armor,
                              List<EquipmentRef> inventory) {
    public record AbilityOutput(int score, int modifier) { }
}
