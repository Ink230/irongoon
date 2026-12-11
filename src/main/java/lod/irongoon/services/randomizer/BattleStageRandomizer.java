package lod.irongoon.services.randomizer;

import lod.irongoon.config.IrongoonConfig;

import java.util.Set;

public class BattleStageRandomizer {
    // Empty retail DRGN0 stage slots leave normal attack scripts without a stage model.
    private static final Set<Integer> STAGES_WITHOUT_MODELS = Set.of(19, 20, 32, 34, 43, 48, 57);
    private static final BattleStageRandomizer INSTANCE = new BattleStageRandomizer();
    public static BattleStageRandomizer getInstance() { return INSTANCE; }

    private BattleStageRandomizer() {}

    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final StatsRandomizer statRandomizer = StatsRandomizer.getInstance();

    public int maintainStock(final int battleStageId) {
        return battleStageId;
    }

    public int randomRandom(final int battleStageId) {
        final var result = statRandomizer.calculateRandomNumberWithBoundsNoSeed(0, this.getBattleUpperBound());
        return this.resolveBattleStage(result, battleStageId);
    }

    public int randomFixed(final int battleStageId, final int uniqueModifier) {
        final var result = statRandomizer.calculateRandomNumberWithBounds(0, this.getBattleUpperBound(), uniqueModifier);
        return this.resolveBattleStage(result, battleStageId);
    }

    private int getBattleUpperBound() {
        return this.usingCustomBattleStageList() ? config.battleStageList.size() - 1 : config.battleStageSize - 1;
    }

    private boolean usingCustomBattleStageList() {
        return !config.battleStageList.isEmpty();
    }

    private int resolveBattleStage(final int result, final int battleStageId) {
        final int stageCount = this.getBattleUpperBound() + 1;
        for (int offset = 0; offset < stageCount; offset++) {
            final int index = (result + offset) % stageCount;
            final int candidate = this.usingCustomBattleStageList() ? config.battleStageList.get(index) : index;
            if (!STAGES_WITHOUT_MODELS.contains(candidate)) return candidate;
        }

        return battleStageId;
    }
}
