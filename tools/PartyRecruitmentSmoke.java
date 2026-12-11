import it.unimi.dsi.fastutil.ints.IntArrayList;
import legend.core.GameEngine;
import legend.core.tags.ListTag;
import legend.core.tags.MapTag;
import legend.core.memory.types.IntRef;
import legend.game.characters.CharacterData2c;
import legend.game.modding.events.gamestate.GameLoadedEvent;
import legend.game.modding.events.gamestate.NewGameEvent;
import legend.game.saves.ConfigEntry;
import legend.game.saves.ReadSaveDataEvent;
import legend.game.saves.WriteSaveDataEvent;
import legend.game.scripting.ScriptFile;
import legend.game.scripting.ScriptState;
import legend.game.submap.SMap;
import legend.game.types.EquipmentSlot;
import legend.game.types.GameState52c;
import legend.game.unpacker.FileData;
import legend.lodmod.LodMod;
import lod.irongoon.config.IrongoonCampaignConfig;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.config.IrongoonConfigCodec;
import lod.irongoon.config.IrongoonConfigSchema;
import lod.irongoon.services.PartyRecruitment;
import lod.irongoon.services.randomizer.PartyRecruitmentRandomizer;
import org.legendofdragoon.modloader.ModManager;
import org.legendofdragoon.modloader.registries.Registries;
import org.legendofdragoon.modloader.registries.RegistryId;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Standalone native-engine smoke checks; run in a disposable SC distribution with the built mod. */
public final class PartyRecruitmentSmoke {
    private static final RegistryId SAVE_ID = new RegistryId("irongoon", "party_recruitment");
    private static final PartyRecruitment RECRUITMENT = PartyRecruitment.getInstance();
    private static int checks;
    private static GameState52c game;
    private static int[] mapping;
    private static int[] startingLevels;

    public static void main(final String[] args) throws Exception {
        final var modAccess = GameEngine.class.getDeclaredField("MOD_ACCESS");
        modAccess.setAccessible(true);
        ((ModManager.Access)modAccess.get(null)).findMods(Path.of("mods"), "3.0.0");
        check(GameEngine.bootMods(Set.of("lod_core", "lod", "irongoon")).isEmpty(), "all mods loaded");
        final var registryAccess = GameEngine.class.getDeclaredField("REGISTRY_ACCESS");
        registryAccess.setAccessible(true);
        ((Registries.Access)registryAccess.get(null)).initializeRemaining();
        check(GameEngine.MODS.getFailedToLoad().isEmpty(), "event handlers loaded");
        check(IrongoonConfigSchema.KEYS.size() == 128, "configuration schema has 128 settings");

        seededMapping();
        start("STOCK", "REPLACE", "STORY_CONTROLLED", true);
        check(mapping[0] != 0, "starting character is shuffled");
        check(game.charIds_88.getInt(0) == mapping[0], "starting party uses assigned character");
        final var startingWeapon = game.charData_32c.get(mapping[0]).getEquipment(EquipmentSlot.WEAPON);
        check(startingWeapon == legend.lodmod.LodEquipment.BROAD_SWORD.get(), "starter inherits Dart's weapon");
        check(availableCount() == 1, "only starting recruit is available");
        final ScriptState<?> starterRead = script(0x208, 0xf000011, 0x2000009);
        check(starterRead.getStor(9) == 0, "story scripts see the original starting role");
        final Set<RegistryId> ownAdditions = Set.copyOf(game.charData_32c.get(mapping[1]).getAllAdditions());
        final ScriptState<?> join = script(0x208, 0x1000000, 3, 0x5000074,
            0x208, 0x5000074, 0x2000008,
            0x208, 0x1000000, 1, 0xf000111);
        check(join.getStor(8) == 3, "same VM reads original role flags after joining");
        check(availableCount() == 2 && available(mapping[1]), "join unlocks assigned recruit");
        check(game.charData_32c.get(mapping[1]).getEquipment(EquipmentSlot.WEAPON) == legend.lodmod.LodEquipment.SPEAR.get(), "recruit inherits slot weapon");
        check(game.charData_32c.get(mapping[1]).level_12 == startingLevels[1], "recruit inherits Lavitz's level");
        check(Set.copyOf(game.charData_32c.get(mapping[1]).getAllAdditions()).equals(ownAdditions), "recruit keeps its own additions");

        script(0x208, 0x1000000, 4, 0x5000074,
            0x208, 0x1000000, -1, 0xf000111);
        check(!available(mapping[1]), "story-controlled temporary removal");
        script(0x208, 0x1000000, 3, 0x5000074);
        check(available(mapping[1]), "temporary return restores assigned recruit");
        game.charData_32c.get(mapping[1]).level_12 = 17;
        game.charData_32c.get(mapping[1]).xp_00 = 1234;
        game.charData_32c.get(mapping[1]).equip(EquipmentSlot.HELMET, legend.lodmod.LodEquipment.LEGEND_CASQUE.get());
        replace(1, 5);
        check(!available(mapping[1]) && available(mapping[5]), "replacement removes predecessor and adds successor");
        check(game.charData_32c.get(mapping[5]).getEquipment(EquipmentSlot.WEAPON) == legend.lodmod.LodEquipment.SPEAR.get(), "successor inherits outgoing equipment");
        check(game.charData_32c.get(mapping[5]).getEquipment(EquipmentSlot.HELMET) == legend.lodmod.LodEquipment.LEGEND_CASQUE.get(), "successor inherits currently equipped helmet");
        check(game.charData_32c.get(mapping[5]).level_12 == 17 && game.charData_32c.get(mapping[5]).xp_00 == 1234, "successor inherits earned level and XP exactly");
        saveRoundTrip();

        start("STOCK", "RETAIN_AND_ADD", "IGNORED", true);
        join(1);
        script(0x208, 0x1000000, 4, 0x5000074,
            0x208, 0x1000000, -1, 0xf000111);
        check(available(mapping[1]) && game.charIds_88.contains(mapping[1]), "ignored removal retains roster and active party");
        script(0x208, 0x1000000, 3, 0x5000074);
        script(0x208, 0x1000000, 0x300, 0x5000074);
        check(available(mapping[1]), "ignored removal handles shifted backup flags");
        script(0x208, 0x1000000, 3, 0x5000074);
        replace(1, 5);
        check(available(mapping[1]) && available(mapping[5]), "retain and add keeps both recruits");
        join(2);
        replace(2, 8);
        check(available(mapping[2]) && available(mapping[8]), "retain and add handles Shana/Miranda");
        for(final int role : new int[] {3, 4, 6, 7}) join(role);
        check(availableCount() == 9, "retention permits all nine unique recruits");
        check(game.charIds_88.size() <= 3, "retention does not expand active party size");

        for(final String unlock : new String[] {"PERMANENTLY", "STORY_CONTROLLED"}) {
            start(unlock, "REPLACE", "STORY_CONTROLLED", true);
            check(availableCount() == 9, unlock + " unlocks all at campaign start");
            final CharacterData2c earlyRecruit = game.charData_32c.get(mapping[1]);
            earlyRecruit.xp_00 = 12345;
            earlyRecruit.level_12 = 20;
            join(1);
            check(earlyRecruit.xp_00 == 12345 && earlyRecruit.level_12 == 20, "later story join does not reset unlocked progress");
            script(0x208, 0x1000000, 4, 0x5000074);
            replace(1, 5);
            check(availableCount() == 9, unlock + " takes precedence over temporary and replacement removals");
        }

        start("STOCK", "RETAIN_AND_ADD", "STORY_CONTROLLED", false);
        join(1);
        replace(1, 5);
        check(available(1) && available(5), "retention works without recruitment shuffle");
        start("STOCK", "REPLACE", "STORY_CONTROLLED", false);
        check(RECRUITMENT.writeSave() == null, "stock campaign has no recruitment projection or save payload");
        check(game.charIds_88.getInt(0) == 0, "stock starter unchanged");
        final var legacy = IrongoonConfigCodec.read("legacy", "enableAllCharacters: STOCK\nbattleParty: STOCK\n");
        check(legacy.values().get("partyRecruitment").equals("STOCK"), "old profiles default to stock recruitment");
        for(final String key : new String[] {"partyRecruitment", "partyRecruitmentReplacements", "partyRecruitmentTemporaryRemovals"}) {
            check(IrongoonConfigSchema.setting(key).section() == IrongoonConfigSchema.Section.PARTY, key + " is in PARTY");
            check(IrongoonConfigSchema.setting(key).lifecycle() == IrongoonConfigSchema.Lifecycle.NEW_CAMPAIGN_ONLY, key + " is new-campaign only");
        }
        System.out.println("PASS: " + checks + " native recruitment checks");
        System.exit(0);
    }

    private static void seededMapping() {
        final IrongoonConfig config = IrongoonConfig.getInstance();
        for(int seed = 0; seed < 100; seed++) {
            config.seed = seed;
            final int[] first = PartyRecruitmentRandomizer.getInstance().randomizeCampaign(9);
            check(Arrays.equals(first, PartyRecruitmentRandomizer.getInstance().randomizeCampaign(9)), "mapping repeats for seed " + seed);
            check(Arrays.stream(first).distinct().count() == 9, "mapping has no duplicate characters for seed " + seed);
        }
    }

    @SuppressWarnings("unchecked")
    private static void start(final String unlock, final String replacements, final String removals, final boolean random) {
        GameEngine.SCRIPTS.clear();
        final Map<String, Object> values = new LinkedHashMap<>(IrongoonConfigSchema.blueprintValues());
        values.put("publicSeed", "1");
        values.put("useRandomSeedOnNewCampaign", false);
        values.put("enableAllCharacters", unlock);
        values.put("enableAllDragoons", "STOCK");
        values.put("partyRecruitment", random ? "RANDOM_CAMPAIGN" : "STOCK");
        values.put("partyRecruitmentReplacements", replacements);
        values.put("partyRecruitmentTemporaryRemovals", removals);
        values.put("battleParty", "STOCK");
        final ConfigEntry<String> entry = (ConfigEntry<String>)GameEngine.REGISTRIES.config.getEntry(new RegistryId("irongoon", "irongoon_config_snapshot")).get();
        IrongoonCampaignConfig.getInstance().stageSnapshot(GameEngine.CONFIG, entry, "recruitment-smoke", IrongoonConfigCodec.fromValues("smoke", values));
        game = new GameState52c();
        LodMod.RETAIL_CAMPAIGN_TYPE.get().setUpNewCampaign(game);
        startingLevels = game.charData_32c.stream().mapToInt(character -> character.level_12).toArray();
        GameEngine.EVENTS.postEvent(new NewGameEvent(game));
        GameEngine.EVENTS.postEvent(new GameLoadedEvent(game));
        legend.game.Scus94491BpeSegment_800b.gameState_800babc8 = game;
        legend.game.EngineStates.currentEngineState_8004dd04 = new SMap();
        legend.game.Scus94491BpeSegment_8004.loadEngineStateFunctions(legend.game.EngineStates.currentEngineState_8004dd04);
        GameEngine.SCRIPTS.setFramesPerTick(1);
        final MapTag saved = RECRUITMENT.writeSave();
        mapping = new int[9];
        for(int role = 0; role < 9; role++) mapping[role] = saved == null ? role : saved.get("roles").asList().get(role).asMap().get("character").asInt().get();
    }

    private static ScriptState<?> script(final int... instructions) {
        final ByteBuffer bytes = ByteBuffer.allocate((instructions.length + 2) * 4).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putInt(4);
        for(final int instruction : instructions) bytes.putInt(instruction);
        bytes.putInt(0);
        final ScriptState<?> state = GameEngine.SCRIPTS.allocateScriptState("Recruitment smoke", null);
        state.loadScriptFile(new ScriptFile("recruitment-smoke", bytes.array()));
        state.setTicker((ignored, data) -> check(!RECRUITMENT.isProjecting() && game.charData_32c.get(0).template.getRegistryId().entryId().toString().equals("dart"), "native ticker sees actual identities"));
        GameEngine.SCRIPTS.tick();
        check(!RECRUITMENT.isProjecting(), "story projection is scoped to VM");
        state.deallocate();
        return state;
    }

    private static void join(final int role) {
        if(game.charIds_88.size() < 3) {
            script(0x208, 0x1000000, 3, 0x5000000 | 115 + role,
                0x208, 0x1000000, role, 0xf000011 | game.charIds_88.size() << 8);
        } else {
            script(0x208, 0x1000000, 3, 0x5000000 | 115 + role);
        }
    }

    private static void replace(final int from, final int to) {
        script(0x208, 0x1000000, 0, 0x5000000 | 115 + from,
            14 << 16 | 2 << 8 | 56, 0x1000000, from, 0x1000000, to,
            0x208, 0x1000000, 3, 0x5000000 | 115 + to);
    }

    private static void saveRoundTrip() {
        final ListTag modData = new ListTag();
        GameEngine.EVENTS.postEvent(new WriteSaveDataEvent(modData));
        check(new ReadSaveDataEvent(modData).get(SAVE_ID) != null, "mod save event contains recruitment state");
        final FileData encoded = new FileData(new byte[1024 * 1024]);
        modData.serialize(encoded, new IntRef());
        final ListTag decoded = new ListTag();
        decoded.deserialize(encoded, new IntRef());
        final int[] before = mapping.clone();
        final var party = new IntArrayList(game.charIds_88);
        final GameState52c restored = new GameState52c();
        for(final CharacterData2c character : game.charData_32c) {
            final MapTag tag = new MapTag();
            character.template.serialize(character, tag);
            restored.addCharacter(character.template.deserialize(tag).make(restored));
        }
        restored.charIds_88.addAll(party);
        GameEngine.EVENTS.postEvent(new GameLoadedEvent(restored));
        GameEngine.EVENTS.postEvent(new ReadSaveDataEvent(decoded));
        game = restored;
        legend.game.Scus94491BpeSegment_800b.gameState_800babc8 = game;
        final MapTag save = RECRUITMENT.writeSave();
        for(int role = 0; role < 9; role++) check(before[role] == save.get("roles").asList().get(role).asMap().get("character").asInt().get(), "saved assignment " + role);
        check(!available(mapping[1]) && available(mapping[5]), "save restores replacement progress");
        script(0x208, 0x5000078, 0x2000008);
        check(game.charIds_88.equals(party), "save preserves active party");
        check(game.charData_32c.get(mapping[5]).level_12 == 17, "binary save preserves inherited level");
        final MapTag malformed = save.clone();
        malformed.get("roles").asList().get(1).asMap().set("character", new legend.core.tags.IntTag(before[0]));
        boolean rejected = false;
        try {
            RECRUITMENT.readSave(malformed);
        } catch(final IllegalStateException expected) {
            rejected = expected.getMessage().contains("duplicate");
        }
        check(rejected, "invalid duplicate assignment in save is rejected");
        final MapTag wrongPolicy = save.clone();
        wrongPolicy.set("policy", new legend.core.tags.StringTag("different campaign"));
        rejected = false;
        try {
            RECRUITMENT.readSave(wrongPolicy);
        } catch(final IllegalStateException expected) {
            rejected = expected.getMessage().contains("settings or seed");
        }
        check(rejected, "mismatched campaign policy is rejected");
        check(RECRUITMENT.writeSave().get("policy").asString().get().equals(save.get("policy").asString().get()), "rejected save does not mutate current recruitment state");
    }

    private static boolean available(final int character) {
        return (game.charData_32c.get(character).partyFlags_04 & 1) != 0;
    }

    private static int availableCount() {
        return (int)game.charData_32c.stream().filter(character -> (character.partyFlags_04 & 1) != 0).count();
    }

    private static void check(final boolean condition, final String message) {
        if(!condition) throw new AssertionError(message);
        checks++;
    }
}
