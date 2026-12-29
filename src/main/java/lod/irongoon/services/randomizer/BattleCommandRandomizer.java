package lod.irongoon.services.randomizer;

import legend.game.combat.encounters.Encounter;
import legend.game.combat.ui.BattleAction;
import legend.game.combat.ui.GatherBattleActionsEvent;
import legend.game.inventory.Item;
import legend.game.modding.events.battle.SpellStatsEvent;
import legend.lodmod.LodBattleActions;
import legend.lodmod.LodMod;
import legend.lodmod.items.AttackItem;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.BattleCommands;
import lod.irongoon.services.EncounterClassification;

import java.util.SplittableRandom;
import java.util.concurrent.ThreadLocalRandom;

import static legend.core.GameEngine.EVENTS;
import static legend.core.GameEngine.REGISTRIES;
import static legend.game.Scus94491BpeSegment_8006.battleState_8006e398;
import static legend.game.Scus94491BpeSegment_800b.gameState_800babc8;

public final class BattleCommandRandomizer {
    private static final BattleCommandRandomizer INSTANCE = new BattleCommandRandomizer();
    private static final long COMMAND_SALT = 0x434F4D4D414E44L;
    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final EncounterClassification encounters = EncounterClassification.getInstance();
    private boolean active;
    private long battleSeed;

    private BattleCommandRandomizer() {}

    public static BattleCommandRandomizer getInstance() {
        return INSTANCE;
    }

    public void begin(final Encounter encounter) {
        this.end();
        if (this.config.battleCommands == BattleCommands.STOCK || !this.encounters.allowsRules(encounter)) return;
        this.battleSeed = switch (this.config.battleCommands) {
            case RANDOM_CAMPAIGN -> this.config.seed ^ COMMAND_SALT ^ encounter.getRegistryId().toString().hashCode();
            case RANDOM_BATTLE -> ThreadLocalRandom.current().nextLong();
            case STOCK -> throw new IllegalStateException("Stock commands do not use a battle seed");
        };
        this.active = true;
    }

    public void end() {
        this.active = false;
    }

    public void gather(final GatherBattleActionsEvent event) {
        this.gather(event, null, 0);
    }

    public void gather(final GatherBattleActionsEvent event, final BattleAction swap, final int swapChance) {
        if (!this.active || battleState_8006e398._54c != 0 || battleState_8006e398.globalMenuBlocks_510 != 0) return;
        final BattleAction attack = event.player.isDragoon() ? LodBattleActions.D_ATTACK.get() : LodBattleActions.ATTACK.get();
        // A missing or blocked attack may reflect a forced script action or a status effect.
        if (!this.available(event, attack)) return;

        this.restrict(event, LodBattleActions.GUARD.get(), this.config.battleCommandGuard);
        this.restrict(event, LodBattleActions.ITEMS.get(), this.config.battleCommandItems);
        this.restrict(event, LodBattleActions.ADDITIONS.get(), this.config.battleCommandAdditions);
        this.restrict(event, LodBattleActions.TRANSFORM.get(), this.config.battleCommandTransform);
        this.restrict(event, LodBattleActions.SPECIAL.get(), this.config.battleCommandSpecial);
        this.restrict(event, LodBattleActions.SPELLS.get(), this.config.battleCommandSpells);
        this.restrict(event, LodBattleActions.ESCAPE.get(), this.config.battleCommandEscape);
        if (swap != null) this.restrict(event, swap, swapChance);

        // Recheck resources each turn. An exhausted inventory or low MP must restore the basic attack.
        final int chance = event.player.isDragoon() ? this.config.battleCommandDragoonAttack : this.config.battleCommandAttack;
        if (this.selected(attack, chance) && (this.hasAttackItem(event) || this.hasAttackSpell(event))) {
            event.disabledActions.add(attack);
        }
    }

    private void restrict(final GatherBattleActionsEvent event, final BattleAction action, final int chance) {
        if (this.available(event, action) && this.selected(action, chance)) event.disabledActions.add(action);
    }

    private boolean selected(final BattleAction action, final int chance) {
        // Independent rolls keep menu rebuilds, form changes and extra actions from rerolling other commands.
        return chance > 0 && new SplittableRandom(this.battleSeed + action.getRegistryId().toString().hashCode()).nextInt(100) < chance;
    }

    private boolean available(final GatherBattleActionsEvent event, final BattleAction action) {
        return event.actions.containsKey(action) && !event.disabledActions.contains(action);
    }

    private boolean hasAttackItem(final GatherBattleActionsEvent event) {
        if (!this.available(event, LodBattleActions.ITEMS.get())) return false;
        for (final var stack : gameState_800babc8.items_2e9) {
            if (!stack.isEmpty() && stack.getItem() instanceof AttackItem && stack.canBeUsedNow(Item.UsageLocation.BATTLE)) return true;
        }
        return false;
    }

    private boolean hasAttackSpell(final GatherBattleActionsEvent event) {
        if (!this.available(event, LodBattleActions.SPELLS.get())) return false;
        final int mp = event.player.stats.getStat(LodMod.MP_STAT.get()).getCurrent();
        for (final var id : event.player.character.getUnlockedSpells()) {
            final var base = REGISTRIES.spells.getEntry(id).get();
            final var spell = EVENTS.postEvent(new SpellStatsEvent(event.player.character, base)).spell;
            if ((spell.targetType_00 & 0x40) != 0 && spell.mp_06 <= mp) return true;
        }
        return false;
    }
}
