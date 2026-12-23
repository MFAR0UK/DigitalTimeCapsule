package dtc.core;

import dtc.model.Capsule;
import java.time.LocalDateTime;

/**
 * Design Pattern: Decorator.
 * This is the common interface for showing a capsule as text.
 * We start with a basic display, then we wrap it with decorators
 * that add more things, like a state badge or a type icon.
 * We can combine decorators in any order, without changing the capsule.
 */
public interface CapsuleDisplay {

    /** Make the text for this capsule. */
    String render(Capsule capsule, LocalDateTime now);
}
