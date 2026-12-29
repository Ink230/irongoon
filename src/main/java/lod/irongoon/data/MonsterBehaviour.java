package lod.irongoon.data;

public enum MonsterBehaviour implements Data<Integer> {
    MAINTAIN_STOCK(0),
    SEEDED_FORMATION(1),
    PASSIVE(2);

    private final int value;

    MonsterBehaviour(final int value) {
        this.value = value;
    }

    @Override
    public Integer getValue() {
        return this.value;
    }
}
