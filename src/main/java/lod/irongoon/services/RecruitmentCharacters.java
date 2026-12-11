package lod.irongoon.services;

import legend.game.characters.CharacterData2c;
import legend.game.types.EquipmentSlot;
import legend.game.types.GameState52c;

import static legend.lodmod.LodMod.SP_STAT;

/** Copies story preparation without replacing the recruited character's identity or additions. */
public final class RecruitmentCharacters {
    private static final RecruitmentCharacters INSTANCE = new RecruitmentCharacters();

    private RecruitmentCharacters() {}

    public static RecruitmentCharacters getInstance() {
        return INSTANCE;
    }

    public CharacterData2c copyStoryCharacter(final GameState52c game, final CharacterData2c source) {
        final CharacterData2c copy = source.template.make(game);
        copy.set(source);
        return copy;
    }

    public void copyProgress(final CharacterData2c source, final CharacterData2c destination, final boolean copyStats) {
        destination.xp_00 = source.xp_00;
        destination.level_12 = source.level_12;
        destination.dlevelXp_0e = source.dlevelXp_0e;
        destination.dlevel_13 = source.dlevel_13;
        destination.status_10 = source.status_10;
        destination.hasTransformed = source.hasTransformed;
        if(copyStats) {
            destination.stats.set(source.stats);
        } else {
            destination.stats.getStat(SP_STAT.get()).setMaxRaw(source.stats.getStat(SP_STAT.get()).getMaxRaw());
            destination.stats.getStat(SP_STAT.get()).setCurrent(source.stats.getStat(SP_STAT.get()).getCurrent());
        }

        for(final EquipmentSlot slot : EquipmentSlot.values()) {
            if(destination.getEquipment(slot) != source.getEquipment(slot)) {
                // Recruitment deliberately bypasses canEquip, including gender and weapon restrictions.
                destination.equip(slot, source.getEquipment(slot));
            }
        }
    }
}
