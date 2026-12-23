package dtc.core;

import dtc.model.Capsule;
import dtc.model.CapsuleDraft;
import dtc.model.CapsuleState;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * The brain of the application. It holds all capsules and all rules.
 *
 * Design Pattern: Singleton.
 * There is only one CapsuleManager in the whole program.
 * The constructor is private, and getInstance() always returns the same object.
 * This way, the console, the GUI, and the notifications all share one state.
 *
 * This class also uses the other patterns:
 * - Factory: CapsuleFactory creates capsules.
 * - Observer: NotificationCenter tells listeners about notifications.
 * - Prototype: TemplateRegistry clones templates.
 * - Decorator: CapsuleDisplay classes decorate capsule text.
 */
public class CapsuleManager {

    // The one and only instance (Singleton).
    private static CapsuleManager instance;

    private final List<Capsule> capsules = new ArrayList<>();
    private final CapsuleFactory factory = new CapsuleFactory();
    private final NotificationCenter notificationCenter = new NotificationCenter();
    private final TemplateRegistry templateRegistry = new TemplateRegistry();
    private final WelcomeMessages welcomeMessages = new WelcomeMessages();
    private FileCapsuleRepository repository;
    private long nextId = 1;

    // The clock. Normally it gives the real time.
    // In tests we can change it to a fake time.
    private Supplier<LocalDateTime> clock = LocalDateTime::now;

    /** Private constructor: nobody can make a second manager (Singleton). */
    private CapsuleManager() {
    }

    /** Singleton: always return the same manager. */
    public static synchronized CapsuleManager getInstance() {
        if (instance == null) {
            instance = new CapsuleManager();
        }
        return instance;
    }

    /** For tests only: forget the instance, so the next getInstance() is fresh. */
    public static synchronized void resetForTests() {
        instance = null;
    }

    /** Set the data file and load capsules from it. */
    public void initStorage(Path dataFile) {
        this.repository = new FileCapsuleRepository(dataFile);
        capsules.clear();
        capsules.addAll(repository.loadAll());
        nextId = capsules.stream().mapToLong(Capsule::getId).max().orElse(0) + 1;
    }

    /** Change the clock. Used in tests to move time forward. */
    public void setClock(Supplier<LocalDateTime> clock) {
        this.clock = clock;
    }

    public LocalDateTime now() {
        return clock.get();
    }

    public NotificationCenter getNotificationCenter() {
        return notificationCenter;
    }

    public TemplateRegistry getTemplateRegistry() {
        return templateRegistry;
    }

    /**
     * Create a capsule from a draft, after the user confirms the preview.
     * Throws IllegalArgumentException with a clear message if the draft is bad.
     */
    public Capsule createCapsule(CapsuleDraft draft) {
        String error = draft.validate(now());
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
        Capsule capsule = factory.create(nextId++, draft, now());
        capsules.add(capsule);
        save();
        return capsule;
    }

    /** All capsules, in the sorting order the user chose. */
    public List<Capsule> getCapsules(SortOption sort) {
        List<Capsule> copy = new ArrayList<>(capsules);
        copy.sort(sort.comparator());
        return copy;
    }

    /** Find one capsule by id, or return null. */
    public Capsule findById(long id) {
        for (Capsule c : capsules) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    /** Search capsules by title. The search ignores big and small letters. */
    public List<Capsule> searchByTitle(String text) {
        String needle = text.toLowerCase();
        List<Capsule> result = new ArrayList<>();
        for (Capsule c : capsules) {
            if (c.getTitle().toLowerCase().contains(needle)) {
                result.add(c);
            }
        }
        return result;
    }

    /**
     * Open a capsule.
     * Rule: the user can open it only when the unlock time came.
     * First open: we mark it opened and return a welcome message and the content.
     * Later opens: the user can read the content again, any number of times.
     */
    public OpenResult openCapsule(long id) {
        Capsule capsule = requireCapsule(id);
        if (!capsule.isUnlockTimeReached(now())) {
            throw new IllegalStateException(
                    "This capsule is still locked. " + capsule.getCountdownText(now()));
        }
        boolean firstTime = !capsule.isOpened();
        if (firstTime) {
            capsule.markOpened();
            save();
        }
        String welcome = firstTime ? welcomeMessages.randomFor(capsule.getType()) : null;
        return new OpenResult(welcome, capsule.getContent(), firstTime);
    }

    /**
     * Delete a capsule.
     * Rule: delete is allowed only after the unlock time came
     * and the user opened the capsule.
     */
    public void deleteCapsule(long id) {
        Capsule capsule = requireCapsule(id);
        if (!capsule.isOpened()) {
            throw new IllegalStateException(
                    "You can delete a capsule only after you open it.");
        }
        capsules.remove(capsule);
        save();
    }

    /**
     * Check all capsules and send notifications that are due:
     * - one day before the unlock time: "ready tomorrow"
     * - at the unlock time: "ready to open now"
     * Flags on the capsule stop the same notification from repeating.
     * The console or GUI should call this when the app starts,
     * and from time to time while it runs.
     */
    public void checkNotifications() {
        LocalDateTime now = now();
        for (Capsule c : capsules) {
            if (c.isOpened()) {
                continue;
            }
            if (!c.isNotifiedDayBefore()
                    && !now.isBefore(c.getUnlockAt().minusDays(1))
                    && now.isBefore(c.getUnlockAt())) {
                c.markNotifiedDayBefore();
                notificationCenter.notifyListeners(new AppNotification(c.getId(),
                        "Your capsule \"" + c.getTitle() + "\" will be ready tomorrow.",
                        now));
            }
            if (!c.isNotifiedReady() && c.isUnlockTimeReached(now)) {
                c.markNotifiedReady();
                notificationCenter.notifyListeners(new AppNotification(c.getId(),
                        "Your capsule \"" + c.getTitle() + "\" is ready to open now.",
                        now));
            }
        }
        save();
    }

    /** Numbers for the dashboard. */
    public DashboardStats getDashboardStats() {
        LocalDateTime now = now();
        int locked = 0, ready = 0, opened = 0;
        Capsule next = null;
        for (Capsule c : capsules) {
            switch (c.getState(now)) {
                case LOCKED -> {
                    locked++;
                    if (next == null || c.getUnlockAt().isBefore(next.getUnlockAt())) {
                        next = c;
                    }
                }
                case READY_TO_OPEN -> ready++;
                case OPENED -> opened++;
            }
        }
        return new DashboardStats(capsules.size(), locked, ready, opened, next);
    }

    /** Decorator in action: build the decorated text for a capsule. */
    public String describe(Capsule capsule) {
        CapsuleDisplay display = new TypeIconDecorator(
                new StateBadgeDecorator(new BasicCapsuleDisplay()));
        return display.render(capsule, now());
    }

    private Capsule requireCapsule(long id) {
        Capsule capsule = findById(id);
        if (capsule == null) {
            throw new IllegalArgumentException("No capsule with id " + id);
        }
        return capsule;
    }

    private void save() {
        if (repository != null) {
            repository.saveAll(capsules);
        }
    }

    /** The result of opening a capsule: welcome message (first time) and content. */
    public record OpenResult(String welcomeMessage, String content, boolean firstTime) {
    }
}
