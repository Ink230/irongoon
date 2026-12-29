import legend.core.GameEngine;
import legend.game.combat.Battle;
import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.combat.encounters.Encounter;
import legend.game.combat.types.BattleStateEf4;
import legend.game.combat.ui.GatherBattleActionsEvent;
import legend.game.inventory.ItemStack;
import legend.game.types.GameState52c;
import legend.lodmod.LodBattleActions;
import legend.lodmod.LodEncounters;
import legend.lodmod.LodItems;
import legend.lodmod.LodMod;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.config.IrongoonConfigCodec;
import lod.irongoon.data.BattleCommands;
import lod.irongoon.services.EncounterClassification;
import lod.irongoon.services.randomizer.BattleCommandRandomizer;
import org.legendofdragoon.modloader.ModManager;
import org.legendofdragoon.modloader.registries.Registries;

import java.nio.file.Path;
import java.util.Set;

import static legend.game.Scus94491BpeSegment_8006.battleState_8006e398;
import static legend.game.Scus94491BpeSegment_800b.gameState_800babc8;

/** Run against a disposable SC distribution with the shaded mod and gfx/fonts present. */
public final class BattleCommandSmoke {
    public static void main(final String[] args) throws Exception {
        final var modAccess = GameEngine.class.getDeclaredField("MOD_ACCESS");
        modAccess.setAccessible(true);
        ((ModManager.Access)modAccess.get(null)).findMods(Path.of("mods"), "3.0.0");
        check(GameEngine.bootMods(Set.of("lod_core", "lod", "irongoon")).isEmpty(), "boot mods");
        final var registryAccess = GameEngine.class.getDeclaredField("REGISTRY_ACCESS");
        registryAccess.setAccessible(true);
        ((Registries.Access)registryAccess.get(null)).initializeRemaining();
        check(GameEngine.MODS.getFailedToLoad().isEmpty(), "load event handlers");
        final var legacy = IrongoonConfigCodec.read("old profile", "battleParty: STOCK");
        for(final String key : Set.of("additionGuideColour", "additionCounterColour", "battleCommands")) {
            check("STOCK".equals(legacy.values().get(key)), "stock migration " + key);
        }
        final var profile = IrongoonConfigCodec.read("battle profile", """
                additionGuideColour: CHARACTER_ELEMENT
                additionCounterColour: CONTRASTING
                battleCommands: RANDOM_CAMPAIGN
                battleCommandItems: 100
                """);
        final var decoded = IrongoonConfigCodec.read("serialized", IrongoonConfigCodec.serializeCanonical(profile));
        check(decoded.values().equals(profile.values()), "campaign round trip");
        for(final int invalid : new int[] {-1, 101}) {
            try {
                IrongoonConfigCodec.read("invalid", "battleCommandAttack: " + invalid);
                throw new AssertionError("accepted invalid command percentage");
            } catch(final IllegalStateException expected) {
                check(expected.getMessage().contains("battleCommandAttack"), "identify invalid command");
            }
        }
        final var classification = EncounterClassification.getInstance();
        check(!classification.allowsRules(LodEncounters.ENCOUNTER_MASTER_TASMAN.get()), "tutorial");
        check(!classification.allowsRules(LodEncounters.ENCOUNTER_SHIRLEY_SHANA_ALBERT.get()), "scripted boss");
        check(classification.isBoss(LodEncounters.ENCOUNTER_SHIRLEY_SHANA_ALBERT.get()), "protected boss");
        check(classification.isBoss(LodEncounters.ENCOUNTER_FEYRBRAND_GREHAM.get()), "ordinary boss");
        check(classification.allowsRules(LodEncounters.ENCOUNTER_FEYRBRAND_GREHAM.get()), "ordinary boss eligible");
        final var goblin = LodEncounters.ENCOUNTER_GOBLIN.get();
        check(classification.allowsRules(goblin) && !classification.isBoss(goblin), "random encounter");

        gameState_800babc8 = new GameState52c();
        LodMod.RETAIL_CAMPAIGN_TYPE.get().setUpNewCampaign(gameState_800babc8);
        battleState_8006e398 = new BattleStateEf4();
        final var player = new PlayerBattleEntity(null, "test", 0, 6, null) {
            @Override public boolean isDragoon() { return false; }
        };
        final var event = actions(player, goblin);
        final var attack = LodBattleActions.ATTACK.get();
        final var guard = LodBattleActions.GUARD.get();
        final var items = LodBattleActions.ITEMS.get();
        event.actions.put(attack, 100);
        event.actions.put(guard, 200);
        event.actions.put(items, 300);
        final var commands = BattleCommandRandomizer.getInstance();
        final var config = IrongoonConfig.getInstance();
        config.battleCommandAttack = config.battleCommandItems = config.battleCommandGuard = 100;
        config.battleCommands = BattleCommands.STOCK;
        commands.begin(goblin);
        commands.gather(event);
        check(event.disabledActions.isEmpty(), "stock");
        config.battleCommands = BattleCommands.RANDOM_CAMPAIGN;
        commands.begin(goblin);
        commands.gather(event);
        check(event.disabledActions.equals(Set.of(guard, items)), "100 percent restrictions retain attack");
        event.disabledActions.clear();
        battleState_8006e398._54c = 1;
        commands.gather(event);
        check(event.disabledActions.isEmpty(), "forced tutorial action");
        battleState_8006e398._54c = 0;
        event.disabledActions.add(attack);
        commands.gather(event);
        check(event.disabledActions.equals(Set.of(attack)), "engine blocks preserved");
        event.disabledActions.clear();
        config.battleCommandItems = 0;
        gameState_800babc8.items_2e9.give(new ItemStack(LodItems.BURN_OUT.get()));
        commands.gather(event);
        check(event.disabledActions.equals(Set.of(attack, guard)), "available offensive item");
        event.disabledActions.clear();
        config.battleCommandGuard = 50;
        for (final var mode : new BattleCommands[]{BattleCommands.RANDOM_CAMPAIGN, BattleCommands.RANDOM_BATTLE}) {
            config.battleCommands = mode;
            commands.begin(goblin);
            commands.gather(event);
            final var result = Set.copyOf(event.disabledActions);
            for (int i = 0; i < 32; i++) {
                if (mode == BattleCommands.RANDOM_CAMPAIGN) commands.begin(goblin);
                event.disabledActions.clear();
                commands.gather(event);
                check(event.disabledActions.equals(result), "stable rolls for " + mode);
            }
            commands.end();
            event.disabledActions.clear();
            commands.gather(event);
            check(event.disabledActions.isEmpty(), "battle ended");
        }
        System.out.println("Battle command smoke passed");
    }

    private static GatherBattleActionsEvent actions(final PlayerBattleEntity player, final Encounter encounter) throws Exception {
        // The encounter parameter was introduced after RB3.
        try {
            return GatherBattleActionsEvent.class.getConstructor(Battle.class, Encounter.class, PlayerBattleEntity.class)
                    .newInstance(null, encounter, player);
        } catch (final NoSuchMethodException rb3) {
            return GatherBattleActionsEvent.class.getConstructor(Battle.class, PlayerBattleEntity.class).newInstance(null, player);
        }
    }

    private static void check(final boolean condition, final String message) {
        if (!condition) throw new AssertionError(message);
    }
}
