package dtc.model;

/**
 * The state of a capsule.
 * LOCKED: the unlock time did not come yet.
 * READY_TO_OPEN: the unlock time came, but the user did not open it yet.
 * OPENED: the user opened it at least one time.
 */
public enum CapsuleState {
    LOCKED("Locked"),
    READY_TO_OPEN("Ready to Open"),
    OPENED("Opened");

    private final String displayName;

    CapsuleState(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
