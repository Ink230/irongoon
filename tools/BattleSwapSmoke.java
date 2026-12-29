import it.unimi.dsi.fastutil.ints.IntList;
import legend.core.GameEngine;
import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.combat.encounters.Encounter;
import legend.game.combat.ui.GatherBattleActionsEvent;
import legend.game.modding.events.battle.BattleSwapCompletedEvent;
import legend.game.modding.events.battle.BattleSwapEvent;
import legend.game.modding.events.battle.BattleSwapEvent.Reason;
import legend.game.types.GameState52c;
import legend.lodmod.LodBattleActions;
import legend.lodmod.LodEncounters;
import legend.lodmod.LodMod;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.config.IrongoonConfigCodec;
import lod.irongoon.data.BattleCharacterSwapping;
import lod.irongoon.data.BattleParty;
import lod.irongoon.services.randomizer.BattleSwapRandomizer;
import org.legendofdragoon.modloader.ModManager;
import org.legendofdragoon.modloader.registries.Registries;

import java.nio.file.Path;
import java.util.Set;

import static legend.game.Scus94491BpeSegment_800b.gameState_800babc8;

/** Native Future policy checks. Run in a disposable spike distribution with Irongoon in mods. */
public final class BattleSwapSmoke {
    private static final BattleSwapRandomizer swaps = BattleSwapRandomizer.getInstance();
    private static PlayerBattleEntity player;
    private static Encounter encounter;

    public static void main(final String[] args) throws Exception {
        final var access = GameEngine.class.getDeclaredField("MOD_ACCESS");
        access.setAccessible(true);
        ((ModManager.Access)access.get(null)).findMods(Path.of("mods"), "3.0.0");
        check(GameEngine.bootMods(Set.of("lod_core", "lod", "irongoon")).isEmpty(), "boot mods");
        final var registry = GameEngine.class.getDeclaredField("REGISTRY_ACCESS");
        registry.setAccessible(true);
        ((Registries.Access)registry.get(null)).initializeRemaining();
        gameState_800babc8 = new GameState52c();
        LodMod.RETAIL_CAMPAIGN_TYPE.get().setUpNewCampaign(gameState_800babc8);
        player = new PlayerBattleEntity(null, "Dart", 0, 6, null);
        final var config = IrongoonConfig.getInstance();
        config.apply(IrongoonConfigCodec.read("legacy", "battleParty: STOCK"));
        encounter = LodEncounters.ENCOUNTER_GOBLIN.get();
        swaps.begin(encounter);
        check(available() && request(Reason.VOLUNTARY).replacement == -1, "manual list");
        check(request(Reason.TURN_END).replacement == -1 && request(Reason.DEATH).replacement == -1, "no automatic swaps");
        config.battleCharacterSwapLimit = 1;
        config.battleCharacterSwapRandomReplacement = true;
        check(request(Reason.VOLUNTARY).replacement == 5, "only living candidate");
        config.battleCharacterSwapRandomReplacement = false;
        check(available(), "no charge on menu open");
        swaps.completed(new BattleSwapCompletedEvent(null, encounter, Reason.VOLUNTARY, player));
        check(!available() && request(Reason.VOLUNTARY).disabled, "one voluntary swap");
        config.battleCharacterSwapForcedRotation = 2;
        config.battleCharacterSwapDeathReplacement = true;
        config.battleCharacterSwapping = BattleCharacterSwapping.DISABLED;
        check(request(Reason.TURN_END).replacement == -1, "first turn");
        check(request(Reason.TURN_END).replacement == 5, "rotation despite voluntary limit");
        check(request(Reason.DEATH).replacement == 5, "death despite voluntary limit");
        final var empty = new BattleSwapEvent(null, encounter, Reason.DEATH, player, IntList.of());
        swaps.request(empty);
        check(empty.replacement == -1, "no living candidate");
        swaps.begin(encounter);
        config.battleCharacterSwapping = BattleCharacterSwapping.STOCK;
        swaps.completed(new BattleSwapCompletedEvent(null, encounter, Reason.DEATH, player));
        check(available(), "automatic swaps free and limit reset");
        config.battleCharacterSwapLockRandomizedParty = true;
        config.battleParty = BattleParty.RANDOM_CAMPAIGN;
        check(!available(), "party lock");
        config.battleParty = BattleParty.STOCK;
        check(available(), "stock party unaffected");
        config.battleCharacterSwapBossOnly = true;
        swaps.begin(encounter);
        check(!available() && request(Reason.DEATH).replacement == -1, "nonboss");
        encounter = LodEncounters.ENCOUNTER_FEYRBRAND_GREHAM.get();
        swaps.begin(encounter);
        check(available() && request(Reason.DEATH).replacement == 5, "boss");
        for(final var mode : BattleCharacterSwapping.values()) {
            config.battleCharacterSwapping = mode;
            final boolean first = available();
            for(int i = 0; i < 32; i++) check(first == available(), "no menu reroll " + mode);
        }
        encounter = LodEncounters.ENCOUNTER_TRAINING.get();
        config.battleCharacterSwapping = BattleCharacterSwapping.DISABLED;
        swaps.begin(encounter);
        check(available() && request(Reason.DEATH).replacement == -1, "training bypass");
        swaps.end();
    }

    private static boolean available() {
        final var event = new GatherBattleActionsEvent(null, encounter, player);
        event.actions.put(LodBattleActions.CHARACTERS.get(), 100);
        swaps.gather(event);
        return !event.disabledActions.contains(LodBattleActions.CHARACTERS.get());
    }

    private static BattleSwapEvent request(final Reason reason) {
        final var event = new BattleSwapEvent(null, encounter, reason, player, IntList.of(5));
        swaps.request(event);
        return event;
    }

    private static void check(final boolean condition, final String label) {
        if(!condition) throw new AssertionError(label);
    }
}
