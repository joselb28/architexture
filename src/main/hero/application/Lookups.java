package hero.application;

import equipment.domain.Equipment;
import equipment.domain.EquipmentRepository;
import hero.domain.Hero;
import hero.domain.HeroRepository;
import shared.domain.DomainException;

final class Lookups {
    private Lookups() { }

    static void requireField(String value) {
        if (value == null || value.isBlank()) {
            throw DomainException.badRequest("INVALID_REQUEST", "Un champ obligatoire est absent.");
        }
    }

    static Hero ownedHero(HeroRepository heroes, String heroId, String playerId) {
        Hero hero = heroes.findById(heroId).orElseThrow(() ->
                DomainException.notFound("HERO_NOT_FOUND", "Le héros " + heroId + " n'existe pas."));
        if (!hero.playerId().equals(playerId)) {
            throw DomainException.forbidden("FORBIDDEN", "Ce héros appartient à un autre joueur.");
        }
        return hero;
    }

    static Equipment equipment(EquipmentRepository equipments, String equipmentId) {
        return equipments.findById(equipmentId).orElseThrow(() ->
                DomainException.notFound("EQUIPMENT_NOT_FOUND", "L'équipement " + equipmentId + " n'existe pas."));
    }
}
