package lod.irongoon.data;

public enum AdditionCounterColour implements Data<Integer> {
    STOCK(0),
    RANDOM_CAMPAIGN(1),
    RANDOM_CHARACTER(2),
    CONTRASTING(3),
    OPPOSING_ELEMENT(4);

    private final int value;

    AdditionCounterColour(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
