package lod.irongoon.data;

public enum EnemyFormation implements Data<Integer> {
    STOCK(0),
    RANDOM_CAMPAIGN(1),
    RANDOM_BATTLE(2);

    private final int value;

    EnemyFormation(final int value) {
        this.value = value;
    }

    @Override
    public Integer getValue() {
        return this.value;
    }
}
