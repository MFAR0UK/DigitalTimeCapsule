package dtc.model;

/**
 * The kind of a capsule.
 * The user picks one of these kinds, or FREE_FORM with a custom name.
 */
public enum CapsuleType {
    FUTURE_SELF("Future Self"),
    MEMORIES("Memories"),
    GOALS_AND_DREAMS("Goals & Dreams"),
    LETTERS("Letters"),
    FREE_FORM("Free-form");

    // The nice name that we show to the user.
    private final String displayName;

    CapsuleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
