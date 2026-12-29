package lod.irongoon.services.randomizer;

import legend.game.combat.encounters.Encounter;
import lod.irongoon.services.OrdinaryEncounters.Context;

import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.ThreadLocalRandom;

public final class EnemyFormationRandomizer {
    private static final EnemyFormationRandomizer INSTANCE = new EnemyFormationRandomizer();

    private EnemyFormationRandomizer() {}

    public static EnemyFormationRandomizer getInstance() {
        return INSTANCE;
    }

    public Encounter campaign(final Context context, final List<Encounter> choices, final long seed) {
        final long area = ((long)context.areaId() << 1) | (context.worldMap() ? 1L : 0L);
        final int source = context.original().getRegistryId().entryId().toString().hashCode();
        final long modifier = 0x464f524d4154494fL ^ (area << 32) ^ Integer.toUnsignedLong(source);
        return choices.get(new SplittableRandom(seed ^ modifier).nextInt(choices.size()));
    }

    public Encounter battle(final List<Encounter> choices) {
        return choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
    }
}
