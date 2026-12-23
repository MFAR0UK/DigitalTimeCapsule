package dtc.core;

import dtc.model.CapsuleType;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Happy welcome messages.
 * When the user opens a capsule, we show one random message
 * that fits the capsule type, then the user continues to the content.
 */
public class WelcomeMessages {

    private static final Map<CapsuleType, List<String>> MESSAGES = Map.of(
            CapsuleType.FUTURE_SELF, List.of(
                    "Hello again. Your past self has something to tell you.",
                    "You made it to this day. Now read what you wrote."),
            CapsuleType.MEMORIES, List.of(
                    "Some moments stay with us forever. Enjoy this one again.",
                    "A small trip back in time is waiting for you."),
            CapsuleType.GOALS_AND_DREAMS, List.of(
                    "Time to check your dream. How far did you go?",
                    "Every big goal starts with one honest page."),
            CapsuleType.LETTERS, List.of(
                    "A letter from the past just arrived.",
                    "Open it slowly. Letters like this are rare."),
            CapsuleType.FREE_FORM, List.of(
                    "Your capsule is ready. Enjoy reading it.",
                    "The wait is over. This moment is yours."));

    private final Random random = new Random();

    /** Pick a random welcome message for this type. */
    public String randomFor(CapsuleType type) {
        List<String> list = MESSAGES.getOrDefault(type, MESSAGES.get(CapsuleType.FREE_FORM));
        return list.get(random.nextInt(list.size()));
    }
}
