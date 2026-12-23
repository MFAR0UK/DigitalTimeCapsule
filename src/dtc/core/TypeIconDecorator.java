package dtc.core;

import dtc.model.Capsule;
import java.time.LocalDateTime;

/**
 * Decorator: adds a small icon and the type name.
 * Example result: "* Future Self | #1 My Letter (unlocks ...)"
 * Each capsule type has its own icon.
 */
public class TypeIconDecorator extends CapsuleDisplayDecorator {

    public TypeIconDecorator(CapsuleDisplay inner) {
        super(inner);
    }

    @Override
    public String render(Capsule capsule, LocalDateTime now) {
        String icon = switch (capsule.getType()) {
            case FUTURE_SELF -> "*";
            case MEMORIES -> "~";
            case GOALS_AND_DREAMS -> "^";
            case LETTERS -> "@";
            case FREE_FORM -> "+";
        };
        return icon + " " + capsule.getTypeDisplayName() + " | "
                + inner.render(capsule, now);
    }
}
