package nz.ac.canterbury.seng302.homehelper.entity;

public enum LivestreamState {
    PENDING(0),
    ACTIVE(1),
    COMPLETED(2),
    TIMED_OUT(3);

    private final int value;

    LivestreamState(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static LivestreamState fromValue(int value) {
        for (LivestreamState state : LivestreamState.values()) {
            if (state.getValue() == value) {
                return state;
            }
        }
        throw new IllegalArgumentException("Invalid state value: " + value);
    }
}
