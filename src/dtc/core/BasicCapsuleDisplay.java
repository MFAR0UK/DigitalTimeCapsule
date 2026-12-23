package dtc.core;

import dtc.model.Capsule;
import java.time.LocalDateTime;

/**
 * The basic display, with no decoration.
 * It shows the id, the title, and the unlock date.
 * Decorators wrap this class and add more text around it.
 */
public class BasicCapsuleDisplay implements CapsuleDisplay {

    @Override
    public String render(Capsule capsule, LocalDateTime now) {
        return "#" + capsule.getId() + " " + capsule.getTitle()
                + " (unlocks " + capsule.getUnlockAt() + ")";
    }
}
