package lod.irongoon.config;

import lod.irongoon.config.presets.IrongoonBlueprint;
import lod.irongoon.data.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.Yaml;

/**
 * Canonical public configuration contract. Ordering is the normalized YAML ordering and
 * therefore deliberately follows the shipped blueprint rather than Java field order.
 */
public final class IrongoonConfigSchema {
    public enum Section {
        GENERAL, ADDITIONS, CHARACTER_STATS, CHARACTER_ELEMENTS, PARTY, DRAGOON_STATS, DRAGOON_ACCESS_AND_ELEMENTS, DRAGOON_SPELLS, MONSTER_STATS_AND_ELEMENTS, SHOPS, ITEMS, ENCOUNTERS
    }

    public enum ControlKind {
        CHECKBOX, DROPDOWN, NUMBER_SPINNER, TEXTBOX, INTEGER_LIST, STRING_LIST
    }

    public enum Lifecycle {
        NEW_CAMPAIGN_ONLY, REBUILT_ON_LOAD, NEXT_OWNING_EVENT, INACTIVE
    }

    public enum ListItemKind {
        NONE, INTEGER, STRING
    }

    public enum EditorCategory {
        NONE, HEXADECIMAL_SEED, ENUM, BATTLE_PARTY_CHARACTER, BATTLE_STAGE, CHARACTER_ELEMENT, DRAGOON_ELEMENT, SHOP_ITEM, SHOP_EQUIPMENT, SHOP_RECALLED
    }

    @FunctionalInterface
    public interface RuntimeGetter {
        Object get(IrongoonConfig config);
    }

    @FunctionalInterface
    public interface RuntimeSetter {
        void set(IrongoonConfig config, Object normalizedValue);
    }

    public record Setting(
        String key,
        List<String> aliases,
        Section section,
        ControlKind control,
        Lifecycle lifecycle,
        Object blueprintValue,
        Class<? extends Enum<?>> enumType,
        List<String> choices,
        Integer minimum,
        Integer maximum,
        String pairedKey,
        ListItemKind listItemKind,
        EditorCategory editorCategory,
        String help,
        RuntimeGetter runtimeGetter,
        RuntimeSetter runtimeSetter
    ) {}
    public static final List<String> KEYS = List.of(("""
        publicSeed,useRandomSeedOnNewCampaign,csvDataOverrides,
        additionUnlocks,additionUnlockLevelLowerBound,additionUnlockLevelUpperBound,additionBaseStats,additionRandomizeDamage,additionDamageLowerPercentBound,additionDamageUpperPercentBound,additionRandomizeSp,additionSpLowerPercentBound,additionSpUpperPercentBound,additionLevelScaling,additionRandomizeDamageScaling,additionDamageScalingLowerPercentBound,additionDamageScalingUpperPercentBound,additionRandomizeSpScaling,additionSpScalingLowerPercentBound,additionSpScalingUpperPercentBound,additionHitTiming,additionHitTimingLowerPercentBound,additionHitTimingUpperPercentBound,additionElements,additionNoElement,additionStatuses,additionStatusChanceLowerBound,additionStatusChanceUpperBound,additionStatusAllowPetrify,additionStatusAllowBewitch,additionStatusAllowConfuse,additionStatusAllowFear,additionStatusAllowStun,additionStatusAllowWeaponBlock,additionStatusAllowDispirit,additionStatusAllowPoison,
        bodyTotalStatsPerLevel,bodyTotalStatsBounds,bodyTotalStatsDistributionPerLevel,hpStatPerLevel,hpStatUpperPercentBound,hpStatLowerPercentBound,speedStatPerLevel,speedStatUpperPercentBound,speedStatLowerPercentBound,characterElements,characterNoElement,characterElementOverride,enableAllCharacters,partyRecruitment,partyRecruitmentReplacements,partyRecruitmentTemporaryRemovals,battleParty,battlePartyOverride,battlePartySize,battlePartyPool,battlePartyDuplicates,
        additionCounterShieldColour,battleCharacterSwapping,battleCharacterSwapRandomReplacement,battleCharacterSwapLimit,battleCharacterSwapForcedRotation,battleCharacterSwapDeathReplacement,battleCharacterSwapLockRandomizedParty,battleCharacterSwapBossOnly,battleCommandChangeCharacter,
        additionGuideColour,additionCounterColour,battleCommands,battleCommandAttack,battleCommandGuard,battleCommandItems,battleCommandAdditions,battleCommandTransform,battleCommandSpecial,battleCommandDragoonAttack,battleCommandSpells,battleCommandEscape,
        enableAllDragoons,dragoonTotalStatsPerLevel,dragoonStatsBounds,dragoonTotalStatsDistributionPerLevel,dragoonElements,dragoonNoElement,dragoonElementOverride,dragoonSpellUnlocks,dragoonSpellRandomizationPool,dragoonSpellStats,dragoonSpellRandomizePower,dragoonSpellPowerLowerPercentBound,dragoonSpellPowerUpperPercentBound,dragoonSpellMpCosts,dragoonSpellMpCostLowerBound,dragoonSpellMpCostUpperBound,dragoonSpellRandomizeAccuracy,dragoonSpellAccuracyLowerBound,dragoonSpellAccuracyUpperBound,dragoonSpellRandomizeStatusChance,dragoonSpellStatusChanceLowerBound,dragoonSpellStatusChanceUpperBound,dragoonSpellElements,dragoonSpellNoElement,dragoonSpellEffects,dragoonSpellAllowDamage,dragoonSpellAllowHealHp,dragoonSpellAllowRestoreMp,dragoonSpellAllowRestoreSp,dragoonSpellAllowRevive,dragoonSpellAllowCleanse,dragoonSpellAllowDrainHp,dragoonSpellAllowDrainMp,dragoonSpellAllowDrainSp,dragoonSpellAllowStatus,dragoonSpellAllowBuff,dragoonSpellAllowDebuff,dragoonSpellAllowRegenHp,dragoonSpellAllowRegenMp,dragoonSpellAllowRegenSp,
        monsterTotalStatsPerLevel,totalStatsMonstersUpperPercentBound,totalStatsMonstersLowerPercentBound,monsterDefenseFloor,monsterMagicDefenseFloor,hpStatMonsters,hpStatMonstersUpperPercentBound,hpStatMonstersLowerPercentBound,speedStatMonsters,speedStatMonstersUpperBound,speedStatMonstersLowerBound,statsVarianceMonsters,monsterElements,noElementMonsters,
        monsterBehaviour,
        shopAvailability,shopQuantity,shopQuantityUpperBound,shopQuantityLowerBound,shopQuantityLogic,shopContents,shopContentsItemPool,shopContentsEquipmentPool,shopContentsRecalled,shopDuplicates,itemCarryLimit,enemyFormation,enemyFormationPool,battleStage,battleStageList,battleMusic,battleDisableTurnRegen,battleDisableHitRegen,battleDisableGuardHealing,escapeChance,escapeChanceUpperBound,escapeChanceLowerBound
        """).replaceAll("\\s", "").split(","));
    public static final Set<String> KEY_SET = Set.copyOf(new LinkedHashSet<>(KEYS));
    public static final Set<String> BOOLEAN_KEYS = Set.of(("""
        battleCharacterSwapRandomReplacement,battleCharacterSwapDeathReplacement,battleCharacterSwapLockRandomizedParty,battleCharacterSwapBossOnly,
        battleDisableTurnRegen,battleDisableHitRegen,battleDisableGuardHealing,useRandomSeedOnNewCampaign,csvDataOverrides,additionRandomizeDamage,additionRandomizeSp,additionRandomizeDamageScaling,additionRandomizeSpScaling,additionNoElement,additionStatusAllowPetrify,additionStatusAllowBewitch,additionStatusAllowConfuse,additionStatusAllowFear,additionStatusAllowStun,additionStatusAllowWeaponBlock,additionStatusAllowDispirit,additionStatusAllowPoison,characterNoElement,battlePartyDuplicates,dragoonNoElement,dragoonSpellRandomizePower,dragoonSpellRandomizeAccuracy,dragoonSpellRandomizeStatusChance,dragoonSpellNoElement,dragoonSpellAllowDamage,dragoonSpellAllowHealHp,dragoonSpellAllowRestoreMp,dragoonSpellAllowRestoreSp,dragoonSpellAllowRevive,dragoonSpellAllowCleanse,dragoonSpellAllowDrainHp,dragoonSpellAllowDrainMp,dragoonSpellAllowDrainSp,dragoonSpellAllowStatus,dragoonSpellAllowBuff,dragoonSpellAllowDebuff,dragoonSpellAllowRegenHp,dragoonSpellAllowRegenMp,dragoonSpellAllowRegenSp
        """).replaceAll("\\s", "").split(","));
    public static final Set<String> INTEGER_KEYS = Set.of(("""
        battleCharacterSwapLimit,battleCharacterSwapForcedRotation,battleCommandChangeCharacter,
        battleCommandAttack,battleCommandGuard,battleCommandItems,battleCommandAdditions,battleCommandTransform,battleCommandSpecial,battleCommandDragoonAttack,battleCommandSpells,battleCommandEscape,
        additionUnlockLevelLowerBound,additionUnlockLevelUpperBound,additionDamageLowerPercentBound,additionDamageUpperPercentBound,additionSpLowerPercentBound,additionSpUpperPercentBound,additionDamageScalingLowerPercentBound,additionDamageScalingUpperPercentBound,additionSpScalingLowerPercentBound,additionSpScalingUpperPercentBound,additionHitTimingLowerPercentBound,additionHitTimingUpperPercentBound,additionStatusChanceLowerBound,additionStatusChanceUpperBound,hpStatUpperPercentBound,hpStatLowerPercentBound,speedStatUpperPercentBound,speedStatLowerPercentBound,battlePartySize,dragoonSpellPowerLowerPercentBound,dragoonSpellPowerUpperPercentBound,dragoonSpellMpCostLowerBound,dragoonSpellMpCostUpperBound,dragoonSpellAccuracyLowerBound,dragoonSpellAccuracyUpperBound,dragoonSpellStatusChanceLowerBound,dragoonSpellStatusChanceUpperBound,totalStatsMonstersUpperPercentBound,totalStatsMonstersLowerPercentBound,monsterDefenseFloor,monsterMagicDefenseFloor,hpStatMonstersUpperPercentBound,hpStatMonstersLowerPercentBound,speedStatMonstersUpperBound,speedStatMonstersLowerBound,shopQuantityUpperBound,shopQuantityLowerBound,itemCarryLimit,escapeChanceUpperBound,escapeChanceLowerBound
        """).replaceAll("\\s", "").split(","));
    public static final Set<String> INTEGER_LIST_KEYS = Set.of("battlePartyOverride", "battlePartyPool", "battleStageList");
    public static final Set<String> STRING_LIST_KEYS = Set.of("characterElementOverride", "dragoonElementOverride", "shopContentsItemPool", "shopContentsEquipmentPool", "shopContentsRecalled");
    public static final Set<String> LEGACY_KEYS = Set.of("hpStatMonster", "speedStatMonster", "dragoonSpellRandomizeMpCost");
    private static final Map<String, Object> BLUEPRINT_VALUES = loadBlueprint();
    private static final Map<String, Setting> SETTINGS = buildSettings();

    static {
        if(KEYS.size() != 155 || KEY_SET.size() != 155) throw new IllegalStateException("Irongoon config schema must contain exactly 155 unique keys");
        if(BLUEPRINT_VALUES.size() != 155 || !BLUEPRINT_VALUES.keySet().equals(KEY_SET)) throw new IllegalStateException("Irongoon config blueprint must contain every canonical setting exactly once");
        if(SETTINGS.size() != 155 || !SETTINGS.keySet().equals(KEY_SET)) throw new IllegalStateException("Irongoon config metadata must contain every canonical setting exactly once");
    }

    private IrongoonConfigSchema() {}

    public static String canonicalKey(final String key) {
        return switch(key) {
            case "hpStatMonster" -> "hpStatMonsters";
            case "speedStatMonster" -> "speedStatMonsters";
            case "dragoonSpellRandomizeMpCost" -> "dragoonSpellMpCosts";
            default -> key;
        };
    }

    public static boolean isKnown(final String key) {
        return KEY_SET.contains(key) || LEGACY_KEYS.contains(key);
    }

    public static Setting setting(final String key) {
        final String canonical = canonicalKey(key);
        if(!KEY_SET.contains(canonical)) throw new IllegalArgumentException("Unknown Irongoon setting " + key);
        return SETTINGS.get(canonical);
    }

    public static List<Setting> settings() {
        return KEYS.stream().map(SETTINGS::get).toList();
    }

    public static Map<String, Object> blueprintValues() {
        return BLUEPRINT_VALUES;
    }

    private static Section section(final String key) {
        if(key.startsWith("addition")) return Section.ADDITIONS;
        if(key.startsWith("dragoonSpell")) return Section.DRAGOON_SPELLS;
        if(key.equals("enableAllDragoons") || key.equals("dragoonElements") || key.equals("dragoonNoElement") || key.equals("dragoonElementOverride")) return Section.DRAGOON_ACCESS_AND_ELEMENTS;
        if(key.startsWith("dragoon")) return Section.DRAGOON_STATS;
        if(key.startsWith("monster") || key.startsWith("hpStatMonsters") || key.startsWith("speedStatMonsters") || key.startsWith("totalStatsMonsters") || key.startsWith("statsVariance") || key.startsWith("noElementMonsters")) return Section.MONSTER_STATS_AND_ELEMENTS;
        if(key.startsWith("shop")) return Section.SHOPS;
        if(key.equals("itemCarryLimit")) return Section.ITEMS;
        if(key.startsWith("battleCommand")) return Section.ENCOUNTERS;
        if(key.startsWith("enemyFormation") || key.startsWith("battleDisable") || key.startsWith("battleStage") || key.startsWith("battleMusic") || key.startsWith("escapeChance")) return Section.ENCOUNTERS;
        if(key.startsWith("character")) return Section.CHARACTER_ELEMENTS;
        if(key.startsWith("battleCharacterSwap")) return Section.PARTY;
        if(key.startsWith("battleParty") || key.startsWith("partyRecruitment") || key.equals("enableAllCharacters")) return Section.PARTY;
        if(key.contains("Stat") || key.startsWith("bodyTotal") || key.startsWith("speed")) return Section.CHARACTER_STATS;
        return Section.GENERAL;
    }

    private static ControlKind control(final String key) {
        if(BOOLEAN_KEYS.contains(key)) return ControlKind.CHECKBOX;
        if(INTEGER_KEYS.contains(key)) return ControlKind.NUMBER_SPINNER;
        if(INTEGER_LIST_KEYS.contains(key)) return ControlKind.INTEGER_LIST;
        if(STRING_LIST_KEYS.contains(key)) return ControlKind.STRING_LIST;
        if(key.equals("publicSeed")) return ControlKind.TEXTBOX;
        return ControlKind.DROPDOWN;
    }

    private static Lifecycle lifecycle(final String key) {
        if(key.equals("enableAllCharacters") || key.equals("enableAllDragoons") || key.startsWith("partyRecruitment")) return Lifecycle.NEW_CAMPAIGN_ONLY;
        if(key.endsWith("Colour") && key.startsWith("addition")) return Lifecycle.NEXT_OWNING_EVENT;
        if(key.startsWith("escapeChance")) return Lifecycle.INACTIVE;
        if(section(key) == Section.MONSTER_STATS_AND_ELEMENTS || key.startsWith("shop") || key.startsWith("item") || key.startsWith("enemyFormation") || key.startsWith("battle")) return Lifecycle.NEXT_OWNING_EVENT;
        return Lifecycle.REBUILT_ON_LOAD;
    }

    private static Map<String, Setting> buildSettings() {
        final Map<String, Setting> settings = new LinkedHashMap<>();
        for(final String key : KEYS) {
            final Class<? extends Enum<?>> enumType = enumType(key);
            final RuntimeBinding runtimeBinding = runtimeBinding(key, enumType);
            settings.put(key, new Setting(
                key,
                aliases(key),
                section(key),
                control(key),
                lifecycle(key),
                BLUEPRINT_VALUES.get(key),
                enumType,
                enumType == null ? List.of() : Arrays.stream(enumType.getEnumConstants()).map(Enum::name).toList(),
                minimum(key),
                maximum(key),
                pairedKey(key),
                listItemKind(key),
                editorCategory(key),
                help(key),
                runtimeBinding::get,
                runtimeBinding::set
            ));
        }
        return Map.copyOf(settings);
    }

    private static RuntimeBinding runtimeBinding(final String key, final Class<? extends Enum<?>> enumType) {
        try {
            final Field field = IrongoonConfig.class.getField(key);
            final Class<?> expectedType;
            if(enumType != null) {
                expectedType = enumType;
            } else if(BOOLEAN_KEYS.contains(key)) {
                expectedType = boolean.class;
            } else if(INTEGER_KEYS.contains(key)) {
                expectedType = int.class;
            } else if(INTEGER_LIST_KEYS.contains(key) || STRING_LIST_KEYS.contains(key)) {
                expectedType = List.class;
            } else {
                expectedType = String.class;
            }

            if(expectedType == List.class ? !List.class.isAssignableFrom(field.getType()) : field.getType() != expectedType) {
                throw new IllegalStateException(
                    "Irongoon setting " + key + " expects runtime field type " + expectedType.getTypeName()
                        + " but found " + field.getType().getTypeName()
                );
            }

            final RuntimeBinding binding = new RuntimeBinding(key, field, enumType);
            binding.toRuntimeValue(BLUEPRINT_VALUES.get(key));
            return binding;
        } catch(final NoSuchFieldException exception) {
            throw new IllegalStateException("Irongoon setting " + key + " has no public IrongoonConfig runtime field", exception);
        }
    }

    private record RuntimeBinding(String key, Field field, Class<? extends Enum<?>> enumType) {
        private Object get(final IrongoonConfig config) {
            try {
                final Object value = this.field.get(config);
                if(value instanceof Enum<?> enumValue) return enumValue.name();
                if(value instanceof List<?> listValue) return List.copyOf(listValue);
                return value;
            } catch(final IllegalAccessException exception) {
                throw new IllegalStateException("Unable to read Irongoon runtime setting " + this.key, exception);
            }
        }

        private void set(final IrongoonConfig config, final Object normalizedValue) {
            final Object runtimeValue = this.toRuntimeValue(normalizedValue);
            try {
                this.field.set(config, runtimeValue);
            } catch(final IllegalAccessException | IllegalArgumentException exception) {
                throw new IllegalStateException("Unable to apply Irongoon runtime setting " + this.key, exception);
            }
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private Object toRuntimeValue(final Object normalizedValue) {
            try {
                if(this.enumType != null) return Enum.valueOf((Class) this.enumType, (String) normalizedValue);
                if(normalizedValue instanceof List<?> listValue) return List.copyOf(listValue);
                return normalizedValue;
            } catch(final ClassCastException | IllegalArgumentException exception) {
                throw new IllegalStateException(
                    "Irongoon setting " + this.key + " has incompatible normalized runtime value " + normalizedValue,
                    exception
                );
            }
        }
    }

    private static List<String> aliases(final String key) {
        return LEGACY_KEYS.stream().filter(alias -> canonicalKey(alias).equals(key)).sorted().toList();
    }

    private static Class<? extends Enum<?>> enumType(final String key) {
        return switch(key) {
            case "additionUnlocks" -> AdditionUnlocks.class;
            case "additionBaseStats", "additionLevelScaling" -> AdditionValueMode.class;
            case "additionHitTiming" -> AdditionHitTiming.class;
            case "additionElements" -> AdditionElements.class;
            case "additionStatuses" -> AdditionStatuses.class;
            case "bodyTotalStatsPerLevel", "dragoonTotalStatsPerLevel" -> TotalStatsPerLevel.class;
            case "bodyTotalStatsBounds", "dragoonStatsBounds" -> TotalStatsBounds.class;
            case "bodyTotalStatsDistributionPerLevel", "dragoonTotalStatsDistributionPerLevel" -> TotalStatsDistributionPerLevel.class;
            case "hpStatPerLevel" -> HPStatPerLevel.class;
            case "speedStatPerLevel" -> SpeedStatPerLevel.class;
            case "characterElements" -> CharacterElements.class;
            case "enableAllCharacters" -> EnableAllCharacters.class;
            case "partyRecruitment" -> PartyRecruitment.class;
            case "partyRecruitmentReplacements" -> PartyRecruitmentReplacements.class;
            case "partyRecruitmentTemporaryRemovals" -> PartyRecruitmentTemporaryRemovals.class;
            case "additionGuideColour" -> AdditionGuideColour.class;
            case "additionCounterColour" -> AdditionCounterColour.class;
            case "battleCommands" -> BattleCommands.class;
            case "additionCounterShieldColour" -> AdditionCounterColour.class;
            case "battleCharacterSwapping" -> BattleCharacterSwapping.class;
            case "battleParty" -> BattleParty.class;
            case "enableAllDragoons" -> EnableAllDragoons.class;
            case "dragoonElements" -> DragoonElements.class;
            case "dragoonSpellUnlocks" -> DragoonSpellUnlocks.class;
            case "dragoonSpellRandomizationPool" -> DragoonSpellRandomizationPool.class;
            case "dragoonSpellStats" -> DragoonSpellStats.class;
            case "dragoonSpellMpCosts" -> DragoonSpellMpCosts.class;
            case "dragoonSpellElements" -> DragoonSpellElements.class;
            case "dragoonSpellEffects" -> DragoonSpellEffects.class;
            case "monsterTotalStatsPerLevel" -> TotalStatsMonsters.class;
            case "hpStatMonsters" -> HPStatMonsters.class;
            case "speedStatMonsters" -> SpeedStatMonsters.class;
            case "statsVarianceMonsters" -> StatsVarianceMonsters.class;
            case "monsterElements" -> ElementsMonsters.class;
            case "monsterBehaviour" -> MonsterBehaviour.class;
            case "noElementMonsters" -> NoElementMonsters.class;
            case "shopAvailability" -> ShopAvailability.class;
            case "shopQuantity" -> ShopQuantity.class;
            case "shopQuantityLogic" -> ShopQuantityLogic.class;
            case "shopContents" -> ShopContents.class;
            case "shopDuplicates" -> ShopDuplicates.class;
            case "enemyFormation" -> EnemyFormation.class;
            case "enemyFormationPool" -> EnemyFormationPool.class;
            case "battleStage" -> BattleStage.class;
            case "battleMusic" -> BattleMusic.class;
            case "escapeChance" -> EscapeChance.class;
            default -> null;
        };
    }

    private static Integer minimum(final String key) {
        if(!INTEGER_KEYS.contains(key)) return null;
        if(key.startsWith("additionUnlockLevel")) return 2;
        if(key.equals("battlePartySize")) return 1;
        return 0;
    }

    private static Integer maximum(final String key) {
        if(!INTEGER_KEYS.contains(key)) return null;
        if(key.startsWith("additionUnlockLevel")) return 60;
        if(key.startsWith("battleCommand")) return 100;
        if(key.equals("battlePartySize")) return 3;
        if(key.contains("Accuracy") || key.contains("StatusChance") || key.startsWith("escapeChance")) return 100;
        if(key.startsWith("hpStat") || key.startsWith("speedStat") || key.startsWith("totalStatsMonsters")) return Integer.MAX_VALUE - 20;
        if(key.endsWith("DefenseFloor")) return Integer.MAX_VALUE;
        return Integer.MAX_VALUE - 1;
    }

    private static String pairedKey(final String key) {
        final String candidate = key.contains("Lower") ? key.replace("Lower", "Upper") : key.contains("Upper") ? key.replace("Upper", "Lower") : null;
        return candidate != null && KEY_SET.contains(candidate) ? candidate : null;
    }

    private static ListItemKind listItemKind(final String key) {
        if(INTEGER_LIST_KEYS.contains(key)) return ListItemKind.INTEGER;
        if(STRING_LIST_KEYS.contains(key)) return ListItemKind.STRING;
        return ListItemKind.NONE;
    }

    private static EditorCategory editorCategory(final String key) {
        return switch(key) {
            case "publicSeed" -> EditorCategory.HEXADECIMAL_SEED;
            case "battlePartyOverride", "battlePartyPool" -> EditorCategory.BATTLE_PARTY_CHARACTER;
            case "battleStageList" -> EditorCategory.BATTLE_STAGE;
            case "characterElementOverride" -> EditorCategory.CHARACTER_ELEMENT;
            case "dragoonElementOverride" -> EditorCategory.DRAGOON_ELEMENT;
            case "shopContentsItemPool" -> EditorCategory.SHOP_ITEM;
            case "shopContentsEquipmentPool" -> EditorCategory.SHOP_EQUIPMENT;
            case "shopContentsRecalled" -> EditorCategory.SHOP_RECALLED;
            default -> enumType(key) == null ? EditorCategory.NONE : EditorCategory.ENUM;
        };
    }

    private static String help(final String key) {
        if(key.equals("monsterBehaviour")) return "In verified random battles, favor existing attacks by seed and formation or skip normal actions for non-rare enemies. Duplicates share preferences. Unsupported scripts stay unchanged.";
        if(key.equals("partyRecruitment")) return "Shuffle all nine story recruitment positions, including the starting character, once per campaign. Unlock All Characters takes precedence. New campaign only.";
        if(key.equals("partyRecruitmentReplacements")) return "Replace the outgoing recruit or retain them and add the successor. Unlock All Characters prevents removals. New campaign only.";
        if(key.equals("partyRecruitmentTemporaryRemovals")) return "Follow temporary story absences for the assigned character, or ignore them. Unlock All Characters prevents removals. New campaign only.";
        final String label = key.replaceAll("([a-z])([A-Z])", "$1 $2");
        return Character.toUpperCase(label.charAt(0)) + label.substring(1) + ". " + lifecycle(key).name().replace('_', ' ').toLowerCase(java.util.Locale.ROOT) + ".";
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadBlueprint() {
        final Object document = new Yaml().load(IrongoonBlueprint.YAML);
        if(!(document instanceof Map<?, ?> raw)) throw new IllegalStateException("Irongoon config blueprint is not a YAML mapping");
        final Map<String, Object> values = new LinkedHashMap<>();
        for(final var entry : raw.entrySet()) values.put((String) entry.getKey(), entry.getValue());
        return Map.copyOf(values);
    }
}
