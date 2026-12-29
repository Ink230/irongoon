package lod.irongoon.services;

import legend.game.combat.encounters.Encounter;
import legend.lodmod.LodEncounters;
import legend.lodmod.LodMod;

import java.util.Arrays;
import java.util.Set;

public final class EncounterClassification {
    private static final EncounterClassification INSTANCE = new EncounterClassification();

    // Registry names are stable across randomized music, escape rates and enemy stats.
    private static final Set<String> BOSSES = Set.of(
            "seles_commander", "sandora_elite_sandora_elite_sandora_elite",
            "fruegel_hellena_warden_hellena_warden_senior_warden_senior_warden", "fruegel_rodriguez_guftas",
            "kongol", "kongol_1", "emperor_doel_dragoon_doel", "lloyd", "lloyd_dummy_lloyd",
            "feyrbrand_greham", "divine_dragon_divine_cannon_divine_ball", "shirley_shana_albert",
            "lenus", "lenus_regole", "damia", "syuveil", "belzac", "kanzas",
            "mappi_crafty_thief_crafty_thief", "mappi_gehrich", "gorgaga", "serfius", "danton", "atlow",
            "virage_head_virage_body_virage_arm_", "virage_head_virage_body_virage_arm_virage_arm_",
            "s_virage_head_virage_body_s_virage_arm_", "s_virage_head_s_virage_arm_s_virage_body_",
            "drake_the_bandit", "jiango", "urobolus", "fire_bird", "grand_jewel",
            "ghost_commander_ghost_knight_ghost_knight_ghost_knight_ghost_knight", "kamuy",
            "magician_faust_mazo_mazo_mazo_mazo", "magician_faust", "windigo",
            "polter_helm_polter_armor_polter_sword", "vector_selebus_kubila", "zackwell_lavitzs_spirit",
            "last_kraken", "caterpillar_pupa_imago", "death_rose", "claire_claire", "indora",
            "michael_michael_core_", "dark_doel_light_sword_shadow_blade", "archangel",
            "zieg_feld_missing", "melbu_frahma", "divine_dragoon_ghost_dragon_spirit",
            "ghost_regole_dragon_spirit", "ghostfb_dragon_spirit", "virage_head_virage_body_virage_arm_virage_arm__1"
    );

    // Preserve forced/solo parties, tutorial prompts, dialogue puzzles and scripted outcomes.
    private static final Set<String> PROTECTED_BOSSES = Set.of(
            "seles_commander", "sandora_elite_sandora_elite_sandora_elite", "kongol",
            "lloyd", "shirley_shana_albert", "gorgaga", "serfius", "danton", "atlow",
            "zackwell_lavitzs_spirit", "claire_claire", "indora", "michael_michael_core_",
            "dark_doel_light_sword_shadow_blade", "archangel", "zieg_feld_missing", "melbu_frahma",
            "virage_head_virage_body_virage_arm_virage_arm__1"
    );

    private EncounterClassification() {}

    public static EncounterClassification getInstance() {
        return INSTANCE;
    }

    public boolean isBoss(final Encounter encounter) {
        return BOSSES.contains(this.retailId(encounter));
    }

    public boolean allowsRules(final Encounter encounter) {
        final String id = this.retailId(encounter);
        if (BOSSES.contains(id)) return !PROTECTED_BOSSES.contains(id);
        // Retail formation slots 0–319 and 453–460 are random battles. Leave unreviewed
        // fixed encounters, training, test formations and third-party encounters alone.
        return Arrays.asList(LodEncounters.LEGACY).subList(0, 320).contains(id)
                || Arrays.asList(LodEncounters.LEGACY).subList(453, 461).contains(id);
    }

    private String retailId(final Encounter encounter) {
        if (encounter == null) return "";
        final var id = encounter.getRegistryId();
        return id != null && LodMod.MOD_ID.equals(id.modId()) ? id.entryId().toString() : "";
    }
}
