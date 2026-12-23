package dtc.model;

/**
 * A ready template for a capsule, for example "Letter to Future Me".
 *
 * Design Pattern: Prototype.
 * We keep ready template objects, and when the user wants one,
 * we clone it and give the user a copy to fill in.
 * The original template never changes.
 */
public class CapsuleTemplate implements Cloneable {

    private String name;
    private CapsuleType type;
    private String titleHint;
    private String contentHint;
    private int defaultDays; // Open after this many days, by default.

    public CapsuleTemplate(String name, CapsuleType type, String titleHint,
                           String contentHint, int defaultDays) {
        this.name = name;
        this.type = type;
        this.titleHint = titleHint;
        this.contentHint = contentHint;
        this.defaultDays = defaultDays;
    }

    /** Prototype: make a copy of this template. */
    @Override
    public CapsuleTemplate clone() {
        try {
            return (CapsuleTemplate) super.clone();
        } catch (CloneNotSupportedException e) {
            // This cannot happen because we implement Cloneable.
            throw new IllegalStateException(e);
        }
    }

    // The user can change the copy, so we give setters here.
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public CapsuleType getType() { return type; }
    public void setType(CapsuleType type) { this.type = type; }
    public String getTitleHint() { return titleHint; }
    public void setTitleHint(String titleHint) { this.titleHint = titleHint; }
    public String getContentHint() { return contentHint; }
    public void setContentHint(String contentHint) { this.contentHint = contentHint; }
    public int getDefaultDays() { return defaultDays; }
    public void setDefaultDays(int defaultDays) { this.defaultDays = defaultDays; }
}
