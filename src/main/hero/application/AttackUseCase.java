package hero.application;

import equipment.domain.Equipment;
import equipment.domain.EquipmentRepository;
import equipment.domain.Potion;
import hero.domain.Hero;
import hero.domain.HeroRepository;
import shared.domain.Dice;
import shared.domain.DiceExpression;
import shared.domain.DomainException;

import java.util.List;

/** H9 (et H4 : XP et niveau) : un héros attaque un autre héros de sa partie en cours. */
public class AttackUseCase {
    public static final int ELIMINATION_XP = 300;

    private final HeroRepository heroes;
    private final EquipmentRepository equipments;
    private final GameGateway games;
    private final Dice dice;

    public AttackUseCase(HeroRepository heroes, EquipmentRepository equipments, GameGateway games, Dice dice) {
        this.heroes = heroes;
        this.equipments = equipments;
        this.games = games;
        this.dice = dice;
    }

    public AttackOutput execute(AttackCommand command) {
        Lookups.requireField(command.targetHeroId());
        Hero attacker = Lookups.ownedHero(heroes, command.heroId(), command.playerId());
        Hero target = heroes.findById(command.targetHeroId()).orElseThrow(() ->
                DomainException.notFound("TARGET_NOT_FOUND", "La cible " + command.targetHeroId() + " n'existe pas."));
        if (attacker.id().equals(target.id())) {
            throw DomainException.unprocessable("INVALID_TARGET", "Un héros ne peut pas s'attaquer lui-même.");
        }
        GameGateway.ActiveGame game = games.findActiveGameOf(attacker.id()).orElseThrow(() ->
                DomainException.conflict("HERO_NOT_IN_GAME", "Le héros n'est dans aucune partie en cours."));
        if (!game.heroIds().contains(target.id())) {
            throw DomainException.conflict("TARGET_NOT_IN_SAME_GAME", "La cible n'est pas dans la même partie.");
        }
        if (!attacker.isAlive()) throw DomainException.conflict("HERO_OUT_OF_COMBAT", "L'attaquant est hors combat.");
        if (!target.isAlive()) throw DomainException.conflict("TARGET_OUT_OF_COMBAT", "La cible est hors combat.");

        // --- jet d'attaque ---
        int modifier = attacker.modifier(attacker.attackAbility());
        int roll = dice.roll(20);
        int total = roll + modifier + Hero.PROFICIENCY_BONUS;
        int armorClass = target.armorClass();
        boolean critical = roll == 20;
        String outcome = roll == 1 ? "CRITICAL_MISS" : critical ? "CRITICAL_HIT" : total >= armorClass ? "HIT" : "MISS";

        // --- dégâts : le nombre de dés double sur un critique, pas le bonus ---
        int damage = 0;
        if (outcome.equals("HIT") || critical) {
            DiceExpression expression = attacker.damageDice().plus(modifier);
            if (critical) expression = expression.doubled();
            damage = Math.max(0, expression.roll(dice));
        }
        target.takeDamage(damage);
        HitPointsOutput targetHitPoints = new HitPointsOutput(target.currentHp(), target.maxHp());
        boolean defeated = !target.isAlive();

        // --- récompenses (H4) ---
        int xp = 0;
        EquipmentRef item = null;
        if (defeated) {
            attacker.gainExperience(ELIMINATION_XP);
            xp = ELIMINATION_XP;
            Equipment potion = equipments.findById(Potion.HEALING_POTION_ID).orElse(null);
            if (potion != null && attacker.receive(potion)) item = new EquipmentRef(potion.id(), potion.name());
        }
        heroes.save(attacker);
        heroes.save(target);

        // --- fin de partie (P2) ---
        String gameState = "IN_PROGRESS";
        if (defeated) {
            List<Hero> participants = game.heroIds().stream().map(id -> heroes.findById(id).orElseThrow()).toList();
            List<Hero> standing = participants.stream().filter(Hero::isAlive).toList();
            if (standing.size() == 1) {
                games.finishGame(game.id(), standing.get(0).id());
                participants.forEach(h -> { h.restoreHealth(); heroes.save(h); });
                gameState = "FINISHED";
            }
        }
        return new AttackOutput(attacker.id(), target.id(), roll, total, armorClass, outcome, damage,
                targetHitPoints, defeated, xp, item, gameState);
    }
}
