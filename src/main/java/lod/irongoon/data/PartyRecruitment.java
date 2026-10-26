package lod.irongoon.data;

public enum PartyRecruitment implements Data<Integer> {
    STOCK(0),
    RANDOM_CAMPAIGN(1);

    private final int value;

    PartyRecruitment(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
