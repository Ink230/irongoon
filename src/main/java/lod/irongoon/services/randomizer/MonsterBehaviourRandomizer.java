package lod.irongoon.services.randomizer;

import legend.game.scripting.ScriptFile;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.SplittableRandom;

public final class MonsterBehaviourRandomizer {
    private static final MonsterBehaviourRandomizer INSTANCE = new MonsterBehaviourRandomizer();

    public static MonsterBehaviourRandomizer getInstance() {
        return INSTANCE;
    }

    private MonsterBehaviourRandomizer() {}

    public ScriptFile passive(final ScriptFile script, final int enemyId) {
        final MonsterActionTable table = MonsterActionTable.forEnemy(enemyId);
        if(table == null || !matches(script, table)) return script;

        // Entry 0 checks stor[8] != 0 after status processing. Make the existing
        // skip branch unconditional, retaining cleanup, call 509 and turn flag reset.
        final ByteBuffer copy = ByteBuffer.wrap(script.data.clone()).order(ByteOrder.LITTLE_ENDIAN);
        copy.putInt((script.getEntry(0) + 17) * Integer.BYTES, 1);
        return new ScriptFile(script.name, copy.array());
    }

    public ScriptFile preferActions(final ScriptFile script, final int enemyId, final long seed) {
        final MonsterActionTable table = MonsterActionTable.forEnemy(enemyId);
        if(table == null || !matches(script, table)) return script;

        final ByteBuffer copy = ByteBuffer.wrap(script.data.clone()).order(ByteOrder.LITTLE_ENDIAN);
        final long preference = seed ^ 0x49e92ca11fb32a67L ^ enemyId;
        for(int band = 0; band < 3; band++) {
            // Identical rows should give this enemy the same preference at different HP.
            this.reweight(copy, table.offset() + band * 4, new SplittableRandom(preference));
        }
        if(java.util.Arrays.equals(script.data, copy.array())) return script;
        return new ScriptFile(script.name, copy.array());
    }

    private static boolean matches(final ScriptFile script, final MonsterActionTable table) {
        try {
            final byte[] digest = MessageDigest.getInstance("SHA-256").digest(script.data);
            if(!HexFormat.of().formatHex(digest).equals(table.sha256())) return false;
        } catch(final NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Cannot verify enemy script " + script.name, exception);
        }

        // ScriptFile.setOp changes the live instructions without updating data.
        final ByteBuffer bytes = ByteBuffer.wrap(script.data).order(ByteOrder.LITTLE_ENDIAN);
        for(int i = 0; i < bytes.capacity() / Integer.BYTES; i++) {
            if(script.getOp(i) != bytes.getInt()) return false;
        }
        return true;
    }

    private void reweight(final ByteBuffer copy, final int offset, final SplittableRandom random) {
        // Slots 0..7 use normal attack targeting. Leave the entire row alone if it
        // includes a special routine, even when the other entries look interchangeable.
        final int[] counts = new int[8];
        for(int i = 0; i < 4; i++) {
            final int action = copy.getInt((offset + i) * Integer.BYTES);
            if(action < 0 || action >= counts.length) return;
            counts[action]++;
        }

        // Transfer one of the four rolls from a repeated action to a different
        // existing action. No attack can disappear or cross an HP threshold.
        int choices = 0;
        int index = -1;
        int replacement = -1;
        for(int i = 0; i < 4; i++) {
            final int action = copy.getInt((offset + i) * Integer.BYTES);
            if(counts[action] < 2) continue;
            for(int other = 0; other < counts.length; other++) {
                if(other != action && counts[other] > 0 && random.nextInt(++choices) == 0) {
                    index = offset + i;
                    replacement = other;
                }
            }
        }
        if(index >= 0) copy.putInt(index * Integer.BYTES, replacement);
    }
}
