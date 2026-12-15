package hero.application;

import hero.domain.Hero;
import hero.domain.HeroRepository;

/** H8 : retirer l'arme ou l'armure portée. */
public class UnequipItemUseCase {
    private final HeroRepository heroes;
    private final HeroSheetMapper mapper;

    public UnequipItemUseCase(HeroRepository heroes, HeroSheetMapper mapper) {
        this.heroes = heroes;
        this.mapper = mapper;
    }

    public HeroSheetOutput execute(UnequipCommand command) {
        Hero hero = Lookups.ownedHero(heroes, command.heroId(), command.playerId());
        hero.unequip(command.slot());
        heroes.save(hero);
        return mapper.toOutput(hero);
    }
}
