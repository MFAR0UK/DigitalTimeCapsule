package dtc.core;

import dtc.model.Capsule;
import dtc.model.CapsuleDraft;
import java.time.LocalDateTime;

/**
 * Design Pattern: Factory.
 * This class is the only place that creates Capsule objects.
 * The rest of the program asks the factory, and does not use "new Capsule" itself.
 * If we change how we create capsules one day, we change only this class.
 */
public class CapsuleFactory {

    /**
     * Create a capsule from a checked draft.
     * The manager gives the id and the creation time.
     */
    public Capsule create(long id, CapsuleDraft draft, LocalDateTime createdAt) {
        return new Capsule(
                id,
                draft.getTitle().trim(),
                draft.getContent(),
                draft.getType(),
                draft.getCustomTypeName(),
                createdAt,
                draft.getUnlockAt());
    }
}
