package lod.irongoon.data;

public enum EnemyFormationPool implements Data<Integer> {
    SAME_AREA(0),
    GLOBAL(1);

    private final int value;

    EnemyFormationPool(final int value) {
        this.value = value;
    }

    @Override
    public Integer getValue() {
        return this.value;
    }
}
