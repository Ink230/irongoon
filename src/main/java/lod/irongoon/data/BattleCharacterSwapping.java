package lod.irongoon.data;

public enum BattleCharacterSwapping implements Data<Integer> {
    STOCK(0),
    DISABLED(1),
    RANDOM_BATTLE(2),
    RANDOM_CHARACTER(3),
    RANDOM_TURN(4);

    private final int value;

    BattleCharacterSwapping(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
