package lod.irongoon.services.randomizer;

import legend.core.Config;
import legend.game.characters.Element;
import legend.game.combat.SEffe;
import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.saves.ColourConfigEntry;
import legend.lodmod.LodMod;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.AdditionCounterColour;
import lod.irongoon.data.AdditionGuideColour;
import lod.irongoon.data.DragoonElements;
import org.joml.Vector3f;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static legend.core.GameEngine.CONFIG;
import static legend.core.GameEngine.REGISTRIES;
import static legend.core.GameEngine.RENDERER;

public final class AdditionColourRandomizer {
    private static final AdditionColourRandomizer INSTANCE = new AdditionColourRandomizer();
    private static final long GUIDE = 0x4755494445L;
    private static final long COUNTER = 0x434f554e5445L;
    private static final long SHIELD = 0x534849454c44L;
    private static final float MIN_DISTANCE_SQUARED = 0.25f;
    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private Runnable undo;
    private boolean registeredClose;

    private AdditionColourRandomizer() {}

    public static AdditionColourRandomizer getInstance() {
        return INSTANCE;
    }

    public void restore() {
        if(this.undo == null) return;
        this.undo.run();
        this.undo = null;
    }

    public void apply(final PlayerBattleEntity player) {
        this.apply(player, AdditionCounterColour.STOCK);
    }

    public void apply(final PlayerBattleEntity player, final AdditionCounterColour shieldMode) {
        this.restore();
        final var guideMode = this.config.additionGuideColour;
        final var counterMode = this.config.additionCounterColour;
        if(guideMode == AdditionGuideColour.STOCK && counterMode == AdditionCounterColour.STOCK && shieldMode == AdditionCounterColour.STOCK) return;

        final boolean modern = REGISTRIES.config.hasEntry(LodMod.id("addition_guide_colour"));
        final var legacy = modern ? null : Legacy.capture();
        final var originalGuide = modern ? CONFIG.getConfig(entry("addition_guide_colour")) : unpack(legacy.guide());
        final var originalCounter = modern ? CONFIG.getConfig(entry("addition_counter_attack_guide_colour")) : unpack(legacy.counter());
        final long character = player.character.template.getRegistryId().toString().hashCode();
        final var element = guideMode == AdditionGuideColour.DRAGOON_ELEMENT ? this.dragoon(player) : player.character.getElement();
        final var guide = switch(guideMode) {
            case STOCK -> originalGuide;
            case RANDOM_CAMPAIGN -> randomColour(this.config.seed ^ GUIDE, originalCounter);
            case RANDOM_CHARACTER -> randomColour(this.config.seed ^ GUIDE ^ character, this.characterExclusions(counterMode, shieldMode, originalCounter));
            case CHARACTER_ELEMENT, DRAGOON_ELEMENT -> visible(element.colour);
        };
        final var counter = this.counter(counterMode, COUNTER, character, element, guide, originalCounter);

        if(modern) {
            final var originalShield = CONFIG.getConfig(entry("addition_counter_attack_shield_colour"));
            final var shield = this.counter(shieldMode, SHIELD, character, element, guide, originalShield);
            this.undo = () -> {
                restoreEntry("addition_guide_colour", guide, originalGuide);
                restoreEntry("addition_counter_attack_guide_colour", counter, originalCounter);
                restoreEntry("addition_counter_attack_shield_colour", shield, originalShield);
            };
            if(guide != originalGuide) CONFIG.setConfig(entry("addition_guide_colour"), guide);
            if(counter != originalCounter) CONFIG.setConfig(entry("addition_counter_attack_guide_colour"), counter);
            if(shield != originalShield) CONFIG.setConfig(entry("addition_counter_attack_shield_colour"), shield);
        } else {
            // RB3 writes its global properties after window close, including when quitting mid-battle.
            if(!this.registeredClose) {
                RENDERER.events().onClose(this::restore);
                this.registeredClose = true;
            }
            this.undo = legacy::restore;
            legacy.set(pack(guide), pack(counter), true);
        }
    }

    private static ColourConfigEntry entry(final String name) {
        return (ColourConfigEntry)REGISTRIES.config.getEntry(LodMod.id(name)).get();
    }

    private static void restoreEntry(final String name, final Vector3f applied, final Vector3f original) {
        // A campaign load or a subsequent user edit takes precedence over the old snapshot.
        if(applied != original && CONFIG.getConfig(entry(name)) == applied) CONFIG.setConfig(entry(name), original);
    }

    private Element dragoon(final PlayerBattleEntity player) {
        if(player.isDragoon()) return player.getElement();
        // A cosmetic preview must never consume the next transformation's roll.
        if(this.config.dragoonElements != DragoonElements.RANDOM_TRANSFORM) {
            final var selected = DragoonElementRandomizer.getInstance().resolve(player.character.gameState.charData_32c.indexOf(player.character), player);
            if(selected != null) return selected.get();
        }
        return player.character.template.getElement(player.character);
    }

    private List<Vector3f> characterExclusions(final AdditionCounterColour counter, final AdditionCounterColour shield, final Vector3f stock) {
        final var exclusions = new ArrayList<Vector3f>();
        if(counter == AdditionCounterColour.STOCK) exclusions.add(stock);
        if(counter == AdditionCounterColour.RANDOM_CAMPAIGN) exclusions.add(this.campaignCounter(COUNTER, stock));
        if(shield == AdditionCounterColour.RANDOM_CAMPAIGN) exclusions.add(this.campaignCounter(SHIELD, stock));
        return exclusions;
    }

    // Evaluate every possible element, not just the current attacker, to keep one campaign colour.
    private Vector3f campaignCounter(final long channel, final Vector3f guide) {
        final var exclusions = new ArrayList<Vector3f>();
        switch(this.config.additionGuideColour) {
            case STOCK, RANDOM_CAMPAIGN -> exclusions.add(guide);
            case CHARACTER_ELEMENT, DRAGOON_ELEMENT -> {
                for(final var id : REGISTRIES.elements) exclusions.add(visible(REGISTRIES.elements.getEntry(id).get().colour));
            }
            case RANDOM_CHARACTER -> { }
        }
        return randomColour(this.config.seed ^ channel, exclusions);
    }

    private Vector3f counter(final AdditionCounterColour mode, final long channel, final long character,
                             final Element element, final Vector3f guide, final Vector3f original) {
        return switch(mode) {
            case STOCK -> original;
            case RANDOM_CAMPAIGN -> this.campaignCounter(channel, guide);
            case RANDOM_CHARACTER -> randomColour(this.config.seed ^ channel ^ character, guide);
            case CONTRASTING -> contrast(guide);
            case OPPOSING_ELEMENT -> opposing(element, guide);
        };
    }

    private static Vector3f opposing(final Element element, final Vector3f guide) {
        for(final var id : REGISTRIES.elements) {
            final var candidate = REGISTRIES.elements.getEntry(id).get();
            if(element.isStrongAgainst(candidate) && guide.distanceSquared(candidate.colour) >= MIN_DISTANCE_SQUARED) {
                return visible(candidate.colour);
            }
        }
        return contrast(guide);
    }

    // Both renderers divide by guide channels while rendering counter borders.
    static Vector3f visible(final Vector3f colour) {
        return new Vector3f(colour).max(new Vector3f(1.0f / 255)).min(new Vector3f(1.0f));
    }

    static Vector3f randomColour(final long seed, final Vector3f avoid) {
        return randomColour(seed, List.of(avoid));
    }

    static Vector3f randomColour(final long seed, final List<Vector3f> exclusions) {
        final var random = new Random(seed);
        var best = new Vector3f();
        var bestDistance = -1.0f;
        for(int attempt = 0; attempt < 96; attempt++) {
            final var candidate = new Vector3f(random.nextFloat(), random.nextFloat(), random.nextFloat());
            candidate.setComponent(random.nextInt(3), 1.0f);
            candidate.max(new Vector3f(1.0f / 255));
            float distance = Float.MAX_VALUE;
            for(final var avoid : exclusions) distance = Math.min(distance, candidate.distanceSquared(avoid));
            if(distance >= MIN_DISTANCE_SQUARED) return candidate;
            if(distance > bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }

    static Vector3f contrast(final Vector3f guide) {
        return new Vector3f(guide.x < 0.5f ? 1 : 0.1f, guide.y < 0.5f ? 1 : 0.1f, guide.z < 0.5f ? 1 : 0.1f);
    }

    static int pack(final Vector3f colour) {
        return Math.round(colour.x * 255) | Math.round(colour.y * 255) << 8 | Math.round(colour.z * 255) << 16;
    }

    static Vector3f unpack(final int colour) {
        return new Vector3f(colour & 255, colour >> 8 & 255, colour >> 16 & 255).div(255.0f);
    }

    // These public APIs were removed after RB3. Keep the stable JAR loadable on both engines.
    private record Legacy(int guide, int counter, boolean enabled, int[] borders, int[] saved) {
        static Legacy capture() {
            try {
                final int[] borders = (int[])SEffe.class.getField("additionBorderColours_800fb7f0").get(null);
                return new Legacy((int)Config.class.getMethod("getAdditionOverlayRgb").invoke(null),
                    (int)Config.class.getMethod("getCounterOverlayRgb").invoke(null),
                    (boolean)Config.class.getMethod("changeAdditionOverlayRgb").invoke(null),
                    borders, Arrays.copyOfRange(borders, 6, 12));
            } catch(final ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to read RB3 addition colours", e);
            }
        }

        void set(final int guide, final int counter, final boolean enabled) {
            try {
                Config.class.getMethod("setAdditionOverlayRgb", int.class).invoke(null, guide);
                Config.class.getMethod("setCounterOverlayRgb", int.class).invoke(null, counter);
                if(!enabled) Config.class.getMethod("toggleAdditionOverlayColour").invoke(null);
            } catch(final ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to set RB3 addition colours", e);
            }
        }

        void restore() {
            this.set(this.guide, this.counter, this.enabled);
            System.arraycopy(this.saved, 0, this.borders, 6, this.saved.length);
        }
    }
}
