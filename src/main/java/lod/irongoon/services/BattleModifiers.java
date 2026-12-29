package lod.irongoon.services;

import legend.game.combat.bent.PlayerBattleEntity;
import lod.irongoon.config.IrongoonConfig;

import static legend.lodmod.LodMod.GUARD_HEAL_STAT;

public final class BattleModifiers {
    private static final BattleModifiers INSTANCE = new BattleModifiers();
    private final IrongoonConfig config = IrongoonConfig.getInstance();

    private BattleModifiers() {}

    public static BattleModifiers getInstance() {
        return INSTANCE;
    }

    /** Apply only to initialized, battle-local players in an eligible ordinary encounter. */
    public void apply(final PlayerBattleEntity player) {
        if(this.config.battleDisableTurnRegen) {
            player.hpRegen_134 = 0;
            player.mpRegen_136 = 0;
            player.spRegen_138 = 0;
        }

        if(this.config.battleDisableHitRegen) {
            // SC rebuilds the active values from equipment and temporary bonuses after buffs and turns.
            player.originalSpPerPhysicalHit = 0;
            player.originalMpPerPhysicalHit = 0;
            player.originalSpPerMagicalHit = 0;
            player.originalMpPerMagicalHit = 0;
            player.tempSpPerPhysicalHit_cc = 0;
            player.tempMpPerPhysicalHit_ce = 0;
            player.tempSpPerMagicalHit_d0 = 0;
            player.tempMpPerMagicalHit_d2 = 0;
            player.spPerPhysicalHit_12a = 0;
            player.mpPerPhysicalHit_12c = 0;
            player.spPerMagicalHit_12e = 0;
            player.mpPerMagicalHit_130 = 0;
        }

        if(this.config.battleDisableGuardHealing) {
            player.stats.getStat(GUARD_HEAL_STAT.get()).setRaw(0);
        }
    }
}
