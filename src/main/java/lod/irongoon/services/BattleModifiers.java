package lod.irongoon.services;

import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.inventory.Equipment;
import lod.irongoon.config.IrongoonConfig;

import java.util.function.ToIntFunction;

import static legend.lodmod.LodMod.GUARD_HEAL_STAT;

public final class BattleModifiers {
    private static final BattleModifiers INSTANCE = new BattleModifiers();
    private final IrongoonConfig config = IrongoonConfig.getInstance();

    private BattleModifiers() {}

    public static BattleModifiers getInstance() {
        return INSTANCE;
    }

    /** Call once after SC initializes equipment at battle start or on a swap into an eligible encounter. */
    public void applyAtBattleEntry(final PlayerBattleEntity player) {
        if(this.config.battleDisableTurnRegen) {
            player.hpRegen_134 = this.drainOnly(player, player.hpRegen_134, item -> item.hpRegen);
            player.mpRegen_136 = this.drainOnly(player, player.mpRegen_136, item -> item.mpRegen);
            player.spRegen_138 = this.drainOnly(player, player.spRegen_138, item -> item.spRegen);
        }
        this.apply(player);
    }

    /** On later turns a script may have replaced the equipment total, including with zero. */
    public void apply(final PlayerBattleEntity player) {
        if(this.config.battleDisableTurnRegen) {
            player.hpRegen_134 = Math.min(0, player.hpRegen_134);
            player.mpRegen_136 = Math.min(0, player.mpRegen_136);
            player.spRegen_138 = Math.min(0, player.spRegen_138);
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

    private int drainOnly(final PlayerBattleEntity player, final int current, final ToIntFunction<Equipment> regen) {
        int total = 0;
        int drain = 0;
        for(final Equipment item : player.equipment_11e.values()) {
            final int amount = regen.applyAsInt(item);
            total += amount;
            drain += Math.min(0, amount);
        }

        // Soul Eater and Therapy Ring cancel in SC's sum. Split only an unchanged equipment total.
        return current == total ? drain : current;
    }
}
