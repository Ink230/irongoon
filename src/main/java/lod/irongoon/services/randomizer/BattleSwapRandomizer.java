package lod.irongoon.services.randomizer;

import legend.game.combat.bent.PlayerBattleEntity;
import legend.game.combat.encounters.Encounter;
import legend.game.combat.ui.CharSwapListMenu;
import legend.game.combat.ui.GatherBattleActionsEvent;
import legend.game.modding.events.battle.BattleSwapCompletedEvent;
import legend.game.modding.events.battle.BattleSwapEvent;
import legend.lodmod.LodBattleActions;
import lod.irongoon.config.IrongoonConfig;
import lod.irongoon.data.BattleParty;
import lod.irongoon.services.EncounterClassification;

import java.util.SplittableRandom;
import java.util.concurrent.ThreadLocalRandom;

public final class BattleSwapRandomizer {
    private static final BattleSwapRandomizer INSTANCE = new BattleSwapRandomizer();
    private static final long CHARACTER_SALT = 0x5357415043484152L;
    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final EncounterClassification encounters = EncounterClassification.getInstance();
    private boolean active;
    private boolean inScope;
    private boolean battleAllowed;
    private boolean turnAllowed;
    private int voluntarySwaps;
    private int turns;

    private BattleSwapRandomizer() {}

    public static BattleSwapRandomizer getInstance() {
        return INSTANCE;
    }

    public void begin(final Encounter encounter) {
        this.end();
        this.active = this.encounters.allowsRules(encounter);
        this.inScope = this.active && (!this.config.battleCharacterSwapBossOnly || this.encounters.isBoss(encounter));
        this.battleAllowed = ThreadLocalRandom.current().nextBoolean();
        this.turnAllowed = this.battleAllowed;
    }

    public void end() {
        this.active = false;
        this.inScope = false;
        this.voluntarySwaps = 0;
        this.turns = 0;
    }

    public void playerTurn() {
        this.turnAllowed = ThreadLocalRandom.current().nextBoolean();
    }

    public void gather(final GatherBattleActionsEvent event) {
        if(!this.active) return;
        final var action = LodBattleActions.CHARACTERS.get();
        if(!event.actions.containsKey(action) || event.disabledActions.contains(action)) return;
        if(!this.allowed(event.player) || this.config.battleCharacterSwapRandomReplacement
                && CharSwapListMenu.getLivingCandidates(event.player).isEmpty()) {
            event.disabledActions.add(action);
        }
    }

    public void request(final BattleSwapEvent event) {
        if(!this.active || event.disabled || event.replacement != -1) return;
        switch(event.reason) {
            case VOLUNTARY -> {
                if(!this.allowed(event.player)) {
                    event.disabled = true;
                    return;
                }
                if(!this.config.battleCharacterSwapRandomReplacement) return;
                if(event.candidates.isEmpty()) {
                    event.disabled = true;
                    return;
                }
            }
            case DEATH -> {
                if(!this.inScope || !this.config.battleCharacterSwapDeathReplacement) return;
            }
            case TURN_END -> {
                final int interval = this.config.battleCharacterSwapForcedRotation;
                if(!this.inScope || interval == 0 || ++this.turns < interval) return;
                this.turns = 0;
            }
        }
        if(event.candidates.isEmpty()) return;
        final int index = this.config.battleCharacterSwapRandomReplacement
                ? ThreadLocalRandom.current().nextInt(event.candidates.size()) : 0;
        event.replacement = event.candidates.getInt(index);
    }

    public void completed(final BattleSwapCompletedEvent event) {
        if(this.active && event.reason == BattleSwapEvent.Reason.VOLUNTARY) this.voluntarySwaps++;
    }

    private boolean allowed(final PlayerBattleEntity player) {
        if(!this.inScope) return false;
        if(this.config.battleCharacterSwapLockRandomizedParty && this.config.battleParty != BattleParty.STOCK) return false;
        if(this.config.battleCharacterSwapLimit > 0 && this.voluntarySwaps >= this.config.battleCharacterSwapLimit) return false;
        return switch(this.config.battleCharacterSwapping) {
            case STOCK -> true;
            case DISABLED -> false;
            case RANDOM_BATTLE -> this.battleAllowed;
            case RANDOM_CHARACTER -> new SplittableRandom(this.config.seed ^ CHARACTER_SALT
                    ^ player.character.template.getRegistryId().toString().hashCode()).nextBoolean();
            case RANDOM_TURN -> this.turnAllowed;
        };
    }
}
