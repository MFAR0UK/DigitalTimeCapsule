package dtc.core;

import dtc.model.CapsuleTemplate;
import dtc.model.CapsuleType;
import java.util.ArrayList;
import java.util.List;

/**
 * Keeps the ready capsule templates.
 *
 * Design Pattern: Prototype.
 * The registry holds the original templates.
 * When the user chooses a template, we return a clone (a copy),
 * so the user can change the copy and the original stays safe.
 */
public class TemplateRegistry {

    private final List<CapsuleTemplate> templates = new ArrayList<>();

    public TemplateRegistry() {
        templates.add(new CapsuleTemplate(
                "Letter to Future Me", CapsuleType.FUTURE_SELF,
                "Dear future me",
                "Write about your life now, and what you hope for.", 365));
        templates.add(new CapsuleTemplate(
                "Best Memory", CapsuleType.MEMORIES,
                "A day I never want to forget",
                "Write the memory in detail: who, where, and how it felt.", 180));
        templates.add(new CapsuleTemplate(
                "My Goal", CapsuleType.GOALS_AND_DREAMS,
                "My goal",
                "Write your goal, your plan, and why it matters to you.", 90));
        templates.add(new CapsuleTemplate(
                "Letter to a Friend", CapsuleType.LETTERS,
                "To my friend",
                "Write a letter. You will read it again in the future.", 30));
    }

    /** Names of all templates, to show in a menu. */
    public List<String> getTemplateNames() {
        List<String> names = new ArrayList<>();
        for (CapsuleTemplate t : templates) {
            names.add(t.getName());
        }
        return names;
    }

    /**
     * Prototype in action: return a clone of the template at this index.
     * The caller can change the clone freely.
     */
    public CapsuleTemplate cloneTemplate(int index) {
        return templates.get(index).clone();
    }

    public int size() {
        return templates.size();
    }
}
