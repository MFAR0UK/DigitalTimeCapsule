package dtc.core;

/**
 * Design Pattern: Decorator (the base decorator).
 * A decorator holds another display inside it.
 * It asks the inner display for its text, then adds its own part.
 */
public abstract class CapsuleDisplayDecorator implements CapsuleDisplay {

    // The display that we wrap.
    protected final CapsuleDisplay inner;

    protected CapsuleDisplayDecorator(CapsuleDisplay inner) {
        this.inner = inner;
    }
}
