package dtc.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * The data of a capsule before we create it.
 * We show this draft to the user as a preview.
 * The user checks the data, then confirms, and only then we create the capsule.
 */
public class CapsuleDraft {

    private final String title;
    private final String content;
    private final CapsuleType type;
    private final String customTypeName;
    private final LocalDateTime unlockAt;

    public CapsuleDraft(String title, String content, CapsuleType type,
                        String customTypeName, LocalDateTime unlockAt) {
        this.title = title;
        this.content = content;
        this.type = type;
        this.customTypeName = customTypeName;
        this.unlockAt = unlockAt;
    }

    /**
     * Make a draft from a date only, with no time.
     * Rule from the project: if the user picks a date only,
     * the unlock time is 12:00 AM, the start of that day.
     */
    public static CapsuleDraft ofDateOnly(String title, String content, CapsuleType type,
                                          String customTypeName, LocalDate unlockDate) {
        return new CapsuleDraft(title, content, type, customTypeName,
                LocalDateTime.of(unlockDate, LocalTime.MIDNIGHT));
    }

    /** Check the draft. Return an error text, or null if everything is good. */
    public String validate(LocalDateTime now) {
        if (title == null || title.isBlank()) {
            return "Title must not be empty.";
        }
        if (content == null || content.isBlank()) {
            return "Content must not be empty.";
        }
        if (type == null) {
            return "Please choose a capsule type.";
        }
        if (type == CapsuleType.FREE_FORM
                && (customTypeName == null || customTypeName.isBlank())) {
            return "Please write your custom type name.";
        }
        if (unlockAt == null) {
            return "Please choose an unlock date and time.";
        }
        if (!unlockAt.isAfter(now)) {
            return "Unlock time must be in the future.";
        }
        return null; // No error.
    }

    /** The preview text that the user reads before confirming. */
    public String toPreviewText() {
        String typeName = (type == CapsuleType.FREE_FORM && customTypeName != null)
                ? customTypeName : type.getDisplayName();
        return "Title: " + title + "\n"
                + "Type: " + typeName + "\n"
                + "Unlock at: " + unlockAt + "\n"
                + "Content:\n" + content + "\n"
                + "Warning: after creation, you cannot edit this capsule.";
    }

    public String getTitle() { return title; }
    public String getContent() { return content; }
    public CapsuleType getType() { return type; }
    public String getCustomTypeName() { return customTypeName; }
    public LocalDateTime getUnlockAt() { return unlockAt; }
}
