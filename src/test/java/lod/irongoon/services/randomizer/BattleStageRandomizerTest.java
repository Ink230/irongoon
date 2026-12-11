package lod.irongoon.services.randomizer;

import lod.irongoon.config.IrongoonConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BattleStageRandomizerTest {
    private final IrongoonConfig config = IrongoonConfig.getInstance();
    private final BattleStageRandomizer randomizer = BattleStageRandomizer.getInstance();
    private final List<Integer> originalStages = this.config.battleStageList;

    @AfterEach
    void restoreStageList() {
        this.config.battleStageList = this.originalStages;
    }

    @Test
    void keepsTheEncounterStageWhenAllConfiguredStagesAreEmpty() {
        this.config.battleStageList = List.of(57, 43);

        assertEquals(0, this.randomizer.randomFixed(0, 646));
        assertEquals(0, this.randomizer.randomRandom(0));
    }

    @Test
    void usesAValidStageFromTheConfiguredPool() {
        this.config.battleStageList = List.of(57, 11, 20);

        assertEquals(11, this.randomizer.randomFixed(0, 646));
        assertEquals(11, this.randomizer.randomRandom(0));
    }

    @Test
    void skipsEmptyRetailStagesInTheDefaultPool() {
        this.config.battleStageList = List.of();
        final var emptyStages = Set.of(19, 20, 32, 34, 43, 48, 57);
        for (int modifier = 0; modifier < 256; modifier++) {
            assertFalse(emptyStages.contains(this.randomizer.randomFixed(0, modifier)));
        }
    }
}
