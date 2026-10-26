package lod.irongoon.data;

public enum PartyRecruitmentReplacements implements Data<Integer> {
    REPLACE(0),
    RETAIN_AND_ADD(1);

    private final int value;

    PartyRecruitmentReplacements(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
