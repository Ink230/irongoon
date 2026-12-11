package lod.irongoon.data;

public enum PartyRecruitmentTemporaryRemovals implements Data<Integer> {
    STORY_CONTROLLED(0),
    IGNORED(1);

    private final int value;

    PartyRecruitmentTemporaryRemovals(final int value) {
        this.value = value;
    }

    public Integer getValue() {
        return this.value;
    }
}
