package dtc.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * One digital time capsule.
 *
 * Important rule: after we create a capsule, the user cannot change
 * the title, the content, the type, or the unlock time.
 * That is why these fields are final and there are no setter methods.
 * Only small flags can change: opened, and the two notification flags.
 */
public class Capsule {

    private final long id;
    private final String title;
    private final String content;
    private final CapsuleType type;
    private final String customTypeName; // Used only when type is FREE_FORM.
    private final LocalDateTime createdAt;
    private final LocalDateTime unlockAt;

    private boolean opened;
    private boolean notifiedDayBefore;
    private boolean notifiedReady;

    public Capsule(long id, String title, String content, CapsuleType type,
                   String customTypeName, LocalDateTime createdAt, LocalDateTime unlockAt) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.content = Objects.requireNonNull(content, "content");
        this.type = Objects.requireNonNull(type, "type");
        this.customTypeName = customTypeName;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.unlockAt = Objects.requireNonNull(unlockAt, "unlockAt");
    }

    /**
     * The state is not stored. We calculate it from the time and the opened flag.
     * This way the state is always correct.
     */
    public CapsuleState getState(LocalDateTime now) {
        if (opened) {
            return CapsuleState.OPENED;
        }
        if (!now.isBefore(unlockAt)) {
            return CapsuleState.READY_TO_OPEN;
        }
        return CapsuleState.LOCKED;
    }

    /** True when the unlock time came. */
    public boolean isUnlockTimeReached(LocalDateTime now) {
        return !now.isBefore(unlockAt);
    }

    /**
     * A simple countdown text, for example "2 days, 3 hours, 10 minutes left".
     * If the time came, the text says the capsule is ready.
     */
    public String getCountdownText(LocalDateTime now) {
        if (opened) {
            return "Already opened";
        }
        if (isUnlockTimeReached(now)) {
            return "Ready to open now";
        }
        Duration left = Duration.between(now, unlockAt);
        long days = left.toDays();
        long hours = left.toHoursPart();
        long minutes = left.toMinutesPart();
        long seconds = left.toSecondsPart();
        if (days > 0) {
            return days + " days, " + hours + " hours, " + minutes + " minutes left";
        }
        if (hours > 0) {
            return hours + " hours, " + minutes + " minutes left";
        }
        if (minutes > 0) {
            return minutes + " minutes, " + seconds + " seconds left";
        }
        return seconds + " seconds left";
    }

    /** The type name to show. For FREE_FORM we show the custom name. */
    public String getTypeDisplayName() {
        if (type == CapsuleType.FREE_FORM
                && customTypeName != null && !customTypeName.isBlank()) {
            return customTypeName;
        }
        return type.getDisplayName();
    }

    // Getters. There are no setters for the main data, on purpose.
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public CapsuleType getType() { return type; }
    public String getCustomTypeName() { return customTypeName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUnlockAt() { return unlockAt; }
    public boolean isOpened() { return opened; }
    public boolean isNotifiedDayBefore() { return notifiedDayBefore; }
    public boolean isNotifiedReady() { return notifiedReady; }

    // Only the manager changes these flags, through these methods.
    public void markOpened() { this.opened = true; }
    public void markNotifiedDayBefore() { this.notifiedDayBefore = true; }
    public void markNotifiedReady() { this.notifiedReady = true; }

    /** Used only when we load a capsule from storage. */
    public void restoreFlags(boolean opened, boolean notifiedDayBefore, boolean notifiedReady) {
        this.opened = opened;
        this.notifiedDayBefore = notifiedDayBefore;
        this.notifiedReady = notifiedReady;
    }
}
