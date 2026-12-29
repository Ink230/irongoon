package lod.irongoon.data;

public enum AdditionGuideColour implements Data<Integer> {
    STOCK(0),
    RANDOM_CAMPAIGN(1),
    RANDOM_CHARACTER(2),
    CHARACTER_ELEMENT(3),
    DRAGOON_ELEMENT(4);

    private final int value;

    AdditionGuideColour(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
