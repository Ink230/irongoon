package lod.irongoon.services.randomizer;

import legend.core.Config;
import legend.core.GameEngine;
import legend.core.platform.NoopPlatformManager;
import legend.core.platform.NoopWindow;
import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.saves.ColourConfigEntry;
import legend.game.types.GameState52c;
import legend.lodmod.LodMod;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.AdditionCounterColour;
import lod.irongoon.data.AdditionGuideColour;
import lod.irongoon.data.CharacterElements;
import lod.irongoon.data.DragoonElements;
import org.joml.Vector3f;
import org.legendofdragoon.modloader.ModManager;
import org.legendofdragoon.modloader.registries.Registries;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static lod.irongoon.services.randomizer.AdditionColourRandomizer.*;

/** Run in an isolated SC distribution with the built mod on the classpath and in mods/. */
public final class AdditionColourSmoke {
    public static void main(final String[] args) throws Exception {
        final var fire = new Vector3f(0.94f, 0.04f, 0.04f);
        final var water = new Vector3f(0.3f, 0.7f, 0.9f);
        for(long seed = 0; seed < 512; seed++) {
            final var selected = randomColour(seed, List.of(fire, water));
            check(selected.equals(randomColour(seed, List.of(water, fire))), "campaign colour independent of attack order");
            check(selected.distanceSquared(fire) >= 0.25f && selected.distanceSquared(water) >= 0.25f, "counter contrast");
        }
        final var earth = new Vector3f(0.7f, 0.4f, 0);
        check(earth.z == 0 && pack(visible(earth)) >> 16 == 1, "zero channels render safely");
        check(pack(unpack(0x123456)) == 0x123456 && unpack(255).equals(new Vector3f(1, 0, 0)), "packed RGB");

        final var access = GameEngine.class.getDeclaredField("MOD_ACCESS");
        access.setAccessible(true);
        ((ModManager.Access)access.get(null)).findMods(Path.of("mods"), "3.0.0");
        check(GameEngine.bootMods(Set.of("lod_core", "lod", "irongoon")).isEmpty(), "load mods");
        final var registry = GameEngine.class.getDeclaredField("REGISTRY_ACCESS");
        registry.setAccessible(true);
        ((Registries.Access)registry.get(null)).initializeRemaining();
        final var window = GameEngine.RENDERER.getClass().getDeclaredField("window");
        window.setAccessible(true);
        window.set(GameEngine.RENDERER, new NoopWindow(new NoopPlatformManager(), 320, 240));
        final var game = new GameState52c();
        LodMod.RETAIL_CAMPAIGN_TYPE.get().setUpNewCampaign(game);
        legend.game.Scus94491BpeSegment_800b.gameState_800babc8 = game;
        final var player = new PlayerBattleEntity(null, "Dart", 0, 6, null) {
            @Override public boolean isDragoon() { return false; }
        };
        final var config = IrongoonConfig.getInstance();
        config.characterElements = CharacterElements.STOCK;
        config.dragoonElements = DragoonElements.STOCK;
        config.additionGuideColour = AdditionGuideColour.STOCK;
        config.additionCounterColour = AdditionCounterColour.STOCK;
        final var colours = AdditionColourRandomizer.getInstance();
        final var original = read();
        colours.apply(player);
        check(original.equals(read()), "stock settings untouched");
        for(final var guide : AdditionGuideColour.values()) {
            for(final var counter : AdditionCounterColour.values()) {
                config.additionGuideColour = guide;
                config.additionCounterColour = counter;
                colours.apply(player, counter);
                final var applied = read();
                if(guide != AdditionGuideColour.STOCK) check(!original.getFirst().equals(applied.getFirst()), "guide applied");
                colours.restore();
                check(original.equals(read()), "restored " + guide + " / " + counter);
            }
        }
        System.out.println("Addition colours passed all 25 combinations");
    }

    private static List<?> read() throws Exception {
        if(!GameEngine.REGISTRIES.config.hasEntry(LodMod.id("addition_guide_colour"))) {
            return List.of(Config.class.getMethod("getAdditionOverlayRgb").invoke(null),
                Config.class.getMethod("getCounterOverlayRgb").invoke(null),
                Config.class.getMethod("changeAdditionOverlayRgb").invoke(null));
        }
        return List.of("addition_guide_colour", "addition_counter_attack_guide_colour", "addition_counter_attack_shield_colour").stream()
            .map(key -> GameEngine.CONFIG.getConfig((ColourConfigEntry)GameEngine.REGISTRIES.config.getEntry(LodMod.id(key)).get()))
            .map(Vector3f::new).toList();
    }

    private static void check(final boolean condition, final String label) {
        if(!condition) throw new AssertionError(label);
    }
}
