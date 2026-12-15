package hero;

import equipment.domain.EquipmentRepository;
import hero.api.HeroActionsResource;
import hero.application.*;
import hero.domain.HeroRepository;
import org.glassfish.jersey.server.ResourceConfig;
import shared.domain.Dice;

public class HeroActionsInstaller {
    private final HeroRepository heroes;
    private final EquipmentRepository equipments;
    private final GameGateway games;
    private final Dice dice;

    public HeroActionsInstaller(HeroRepository heroes, EquipmentRepository equipments, GameGateway games, Dice dice) {
        this.heroes = heroes;
        this.equipments = equipments;
        this.games = games;
        this.dice = dice;
    }

    public void install(ResourceConfig resourceConfig) {
        HeroSheetMapper mapper = new HeroSheetMapper();
        resourceConfig.register(new HeroActionsResource(
                new UseItemUseCase(heroes, equipments, dice),
                new EquipItemUseCase(heroes, equipments, mapper),
                new UnequipItemUseCase(heroes, mapper),
                new AddToInventoryUseCase(heroes, equipments, mapper),
                new AttackUseCase(heroes, equipments, games, dice)));
    }
}
