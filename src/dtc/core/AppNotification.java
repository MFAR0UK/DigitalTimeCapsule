package dtc.core;

import java.time.LocalDateTime;

/** One notification for the user, for example "Your capsule is ready tomorrow". */
public class AppNotification {

    private final long capsuleId;
    private final String message;
    private final LocalDateTime createdAt;

    public AppNotification(long capsuleId, String message, LocalDateTime createdAt) {
        this.capsuleId = capsuleId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public long getCapsuleId() { return capsuleId; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "[" + createdAt + "] " + message;
    }
}
