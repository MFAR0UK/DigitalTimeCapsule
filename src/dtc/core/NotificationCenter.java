package dtc.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Design Pattern: Observer (the subject side).
 * Listeners register here. When something happens, the center
 * tells all listeners. The center does not know who they are,
 * and the listeners do not need to keep asking "did something happen?".
 */
public class NotificationCenter {

    private final List<NotificationListener> listeners = new ArrayList<>();
    private final List<AppNotification> history = new ArrayList<>();

    /** Add a listener. */
    public void addListener(NotificationListener listener) {
        listeners.add(listener);
    }

    /** Remove a listener. */
    public void removeListener(NotificationListener listener) {
        listeners.remove(listener);
    }

    /** Send a notification to all listeners and save it in the history. */
    public void notifyListeners(AppNotification notification) {
        history.add(notification);
        for (NotificationListener listener : listeners) {
            listener.onNotification(notification);
        }
    }

    /** All notifications that happened in this run. */
    public List<AppNotification> getHistory() {
        return List.copyOf(history);
    }
}
