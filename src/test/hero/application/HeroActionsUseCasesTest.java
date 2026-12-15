package hero.application;

import hero.domain.EquipmentSlot;
import hero.domain.Hero;
import hero.domain.HeroRepository;
import hero.fixtures.SequenceDice;
import hero.infra.InMemoryHeroRepository;
import org.junit.jupiter.api.Test;
import shared.domain.DomainException;

import static hero.fixtures.HeroFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

class HeroActionsUseCasesTest {
    private final HeroRepository heroes = new InMemoryHeroRepository();
    private final HeroSheetMapper mapper = new HeroSheetMapper();

    HeroActionsUseCasesTest() { heroes.save(thorin()); }

    @Test
    void addToInventory_returnsTheSheetWithTheNewItem() {
        HeroSheetOutput sheet = new AddToInventoryUseCase(heroes, EQUIPMENT, mapper)
                .execute(new ItemCommand("p-1", "h-3", "axe"));
        assertEquals(3, sheet.inventory().size());
        assertEquals("axe", sheet.inventory().get(2).id());
        assertEquals("longsword", sheet.weapon().id()); // pas équipé automatiquement
    }

    @Test
    void addToInventory_errors() {
        AddToInventoryUseCase useCase = new AddToInventoryUseCase(heroes, EQUIPMENT, mapper);
        assertEquals("INVALID_REQUEST", assertThrows(DomainException.class, () -> useCase.execute(new ItemCommand("p-1", "h-3", null))).code());
        assertEquals("EQUIPMENT_NOT_FOUND", assertThrows(DomainException.class, () -> useCase.execute(new ItemCommand("p-1", "h-3", "laser"))).code());
        assertEquals("FORBIDDEN", assertThrows(DomainException.class, () -> useCase.execute(new ItemCommand("p-2", "h-3", "axe"))).code());
        assertEquals("HERO_NOT_FOUND", assertThrows(DomainException.class, () -> useCase.execute(new ItemCommand("p-1", "zz", "axe"))).code());
    }

    @Test
    void equipThenUnequip() {
        new AddToInventoryUseCase(heroes, EQUIPMENT, mapper).execute(new ItemCommand("p-1", "h-3", "dagger"));
        HeroSheetOutput equipped = new EquipItemUseCase(heroes, EQUIPMENT, mapper)
                .execute(new EquipCommand("p-1", "h-3", "dagger", EquipmentSlot.WEAPON));
        assertEquals("dagger", equipped.weapon().id());

        UnequipItemUseCase unequip = new UnequipItemUseCase(heroes, mapper);
        HeroSheetOutput bare = unequip.execute(new UnequipCommand("p-1", "h-3", EquipmentSlot.WEAPON));
        assertNull(bare.weapon());
        assertEquals(3, bare.inventory().size());
        // retirer ce qu'on ne porte pas n'est pas une erreur
        assertNull(unequip.execute(new UnequipCommand("p-1", "h-3", EquipmentSlot.WEAPON)).weapon());
    }

    @Test
    void useItem_reportsTheHitPointsReallyHealed() {
        Hero thorin = heroes.findById("h-3").orElseThrow();
        thorin.addToInventory(item("healing-potion"));
        thorin.takeDamage(9);
        UseItemOutput out = new UseItemUseCase(heroes, EQUIPMENT, new SequenceDice(2, 2)) // 2d4 + 2 = 6
                .execute(new ItemCommand("p-1", "h-3", "healing-potion"));
        assertEquals(6, out.healed());
        assertEquals(12, out.hitPoints().current());
        assertEquals(15, out.hitPoints().max());
    }

    @Test
    void useItem_requiresTheItemInTheInventory() {
        DomainException e = assertThrows(DomainException.class, () ->
                new UseItemUseCase(heroes, EQUIPMENT, new SequenceDice()).execute(new ItemCommand("p-1", "h-3", "healing-potion")));
        assertEquals("ITEM_NOT_IN_INVENTORY", e.code());
    }

    @Test
    void sheetShowsAbilitiesWithModifiers() {
        HeroSheetOutput sheet = mapper.toOutput(heroes.findById("h-3").orElseThrow());
        assertEquals(16, sheet.abilities().get("strength").score());
        assertEquals(3, sheet.abilities().get("strength").modifier());
        assertEquals(-1, sheet.abilities().get("intelligence").modifier());
        assertEquals(15, sheet.hitPoints().max());
    }
}
