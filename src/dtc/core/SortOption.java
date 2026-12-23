package dtc.core;

import dtc.model.Capsule;
import java.util.Comparator;

/** The ways the user can sort the capsule list. */
public enum SortOption {
    UNLOCK_DATE("Unlock date (soonest first)"),
    CREATED_DATE("Created date (newest first)"),
    TITLE("Title (A to Z)");

    private final String displayName;

    SortOption(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** The comparator that does this sorting. */
    public Comparator<Capsule> comparator() {
        return switch (this) {
            case UNLOCK_DATE -> Comparator.comparing(Capsule::getUnlockAt);
            case CREATED_DATE -> Comparator.comparing(Capsule::getCreatedAt).reversed();
            case TITLE -> Comparator.comparing(Capsule::getTitle, String.CASE_INSENSITIVE_ORDER);
        };
    }
}
