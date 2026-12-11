package lod.irongoon.services.randomizer;

import lod.irongoon.config.IrongoonConfig;

import java.util.Random;
import java.util.stream.IntStream;

public final class PartyRecruitmentRandomizer {
    private static final PartyRecruitmentRandomizer INSTANCE = new PartyRecruitmentRandomizer();
    private static final long RECRUITMENT_SEED_MODIFIER = 0x524543525549544cL;

    private final IrongoonConfig config = IrongoonConfig.getInstance();

    private PartyRecruitmentRandomizer() {}

    public static PartyRecruitmentRandomizer getInstance() {
        return INSTANCE;
    }

    public int[] maintainStock(final int count) {
        return IntStream.range(0, count).toArray();
    }

    public int[] randomizeCampaign(final int count) {
        final int[] assignments = this.maintainStock(count);
        final Random random = new Random(this.config.seed ^ RECRUITMENT_SEED_MODIFIER);
        for(int i = assignments.length - 1; i > 0; i--) {
            final int selected = random.nextInt(i + 1);
            final int previous = assignments[i];
            assignments[i] = assignments[selected];
            assignments[selected] = previous;
        }
        return assignments;
    }
}
