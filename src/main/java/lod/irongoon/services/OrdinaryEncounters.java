package lod.irongoon.services;

import legend.core.GameEngine;
import legend.game.combat.encounters.Encounter;
import legend.game.modding.events.gamestate.EncounterEvent;
import legend.game.modding.events.submap.SubmapEncounterEvent;
import legend.game.modding.events.worldmap.WorldMapEncounterEvent;
import legend.game.submap.RetailSubmap;
import legend.game.wmap.WMap;
import legend.game.wmap.WmapStatics;
import legend.lodmod.LodEncounters;
import legend.lodmod.LodMod;
import org.legendofdragoon.modloader.events.EventManager;

import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;

public final class OrdinaryEncounters {
    private static final OrdinaryEncounters INSTANCE = new OrdinaryEncounters();
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    // Union of RetailSubmap.sceneEncounterIds_800f74c4 and WmapStatics.encounterIds_800ef364
    // at f69e89944. Do not expand to adjacent legacy slots: some are fixed encounters.
    private static final List<Integer> SLOTS = IntStream.rangeClosed(0, 459).filter(slot ->
        slot <= 73 || slot >= 75 && slot <= 78 || slot >= 80 && slot <= 82 ||
        slot >= 84 && slot <= 93 || slot >= 95 && slot <= 109 || slot >= 120 && slot <= 169 ||
        slot >= 174 && slot <= 199 || slot >= 230 && slot <= 269 || slot >= 290 && slot <= 319 ||
        slot >= 456
    ).boxed().toList();

    public record Context(Encounter original, boolean worldMap, int areaId, int mapId) {}

    private Context current;
    private Encounter expected;

    private OrdinaryEncounters() {}

    public static OrdinaryEncounters getInstance() {
        return INSTANCE;
    }

    public boolean isEligible(final Encounter encounter) {
        final var classification = EncounterClassification.getInstance();
        if(encounter == null || encounter.getClass() != Encounter.class || encounter.introWaitTicks != 0 ||
            encounter.postCombatSubmapCut != 0xffff || encounter.postCombatSubmapScene != 0xff ||
            !classification.allowsRules(encounter) || classification.isBoss(encounter)) return false;

        final int slot = this.slot(encounter);
        return SLOTS.contains(slot) && this.registered(slot) == encounter;
    }

    public boolean isRare(final Encounter encounter) {
        if(!this.isEligible(encounter)) return false;
        return switch(this.slot(encounter)) {
            case 70, 71, 72, 73, 75, 76, 77, 78, 291, 292, 298, 312 -> true;
            default -> false;
        };
    }

    private int slot(final Encounter encounter) {
        return Arrays.asList(LodEncounters.LEGACY).indexOf(encounter.getRegistryId().entryId().toString());
    }

    @Nullable
    private Encounter registered(final int slot) {
        final var entry = GameEngine.REGISTRIES.encounters.getEntry(LodMod.MOD_ID, LodEncounters.LEGACY[slot]);
        return entry.isValid() ? entry.get() : null;
    }

    public boolean isRandom(final EncounterEvent<?> event) {
        if(!this.isEligible(event.encounter)) return false;
        final int[] area = this.area(event);
        final int source = this.slot(event.encounter);
        if(area.length != 4 || Arrays.stream(area).allMatch(slot -> slot == 0) ||
            Arrays.stream(area).noneMatch(slot -> slot == source)) return false;

        // SC posts the same event for scriptMapTransition, training and random battles.
        // Only the random overload calls prepareEncounter(Encounter, boolean) from prepareEncounter(boolean).
        return WALKER.walk(frames -> {
            final var callers = frames.dropWhile(frame -> frame.getDeclaringClass() != EventManager.class ||
                !frame.getMethodName().equals("postEvent")).skip(1).limit(2).toList();
            if(callers.isEmpty()) return false;
            final var first = callers.getFirst();
            if(event instanceof WorldMapEncounterEvent) {
                return first.getDeclaringClass() == WMap.class && first.getMethodName().equals("handleEncounters") &&
                    first.getDescriptor().equals("(F)V");
            }
            return callers.size() == 2 && first.getDeclaringClass() == RetailSubmap.class &&
                first.getMethodName().equals("prepareEncounter") && callers.get(1).getDeclaringClass() == RetailSubmap.class &&
                callers.get(1).getMethodName().equals("prepareEncounter") && callers.get(1).getDescriptor().equals("(Z)V");
        });
    }

    private int[] area(final EncounterEvent<?> event) {
        if(event instanceof SubmapEncounterEvent submap && submap.sceneId >= 0 && submap.scene != null) return submap.scene;
        if(event instanceof WorldMapEncounterEvent world && world.directionalPathSegment != null) {
            final int index = world.directionalPathSegment.encounterIndex_05;
            final int[][] areas = WmapStatics.encounterIds_800ef364;
            if(index >= 0 && index < areas.length) return areas[index];
        }
        return new int[0];
    }

    public void capture(final EncounterEvent<?> event) {
        this.clear();
        if(!this.isRandom(event)) return;
        if(event instanceof SubmapEncounterEvent submap) {
            this.current = new Context(event.encounter, false, submap.sceneId, submap.submapId);
        } else if(event instanceof WorldMapEncounterEvent world) {
            final var path = world.directionalPathSegment;
            this.current = new Context(event.encounter, true, path.encounterIndex_05, path.pathSegmentIndexAndDirection_00);
        }
        this.expected = event.encounter;
    }

    public List<Encounter> alternatives(final EncounterEvent<?> event, final boolean global) {
        final Encounter source = event.encounter;
        final var slots = global ? SLOTS.stream() : Arrays.stream(this.area(event)).boxed().distinct().filter(SLOTS::contains);
        return slots.map(this::registered).filter(candidate -> candidate != source && this.isEligible(candidate) &&
            candidate.musicIndex == source.musicIndex && candidate.escapeChance == source.escapeChance).toList();
    }

    public void expect(final Encounter selected) {
        this.expected = selected;
    }

    @Nullable
    public Context context(final Encounter actual) {
        return actual == this.expected ? this.current : null;
    }

    public void clear() {
        this.current = null;
        this.expected = null;
    }
}
