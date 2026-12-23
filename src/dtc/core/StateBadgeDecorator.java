package dtc.core;

import dtc.model.Capsule;
import java.time.LocalDateTime;

/**
 * Decorator: adds the state badge and the countdown.
 * Example result: "[Locked] #1 My Letter (unlocks ...) - 3 days left"
 */
public class StateBadgeDecorator extends CapsuleDisplayDecorator {

    public StateBadgeDecorator(CapsuleDisplay inner) {
        super(inner);
    }

    @Override
    public String render(Capsule capsule, LocalDateTime now) {
        return "[" + capsule.getState(now).getDisplayName() + "] "
                + inner.render(capsule, now)
                + " - " + capsule.getCountdownText(now);
    }
}
