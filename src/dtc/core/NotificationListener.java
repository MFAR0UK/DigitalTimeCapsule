package dtc.core;

/**
 * Design Pattern: Observer (the listener side).
 * Any part of the program that wants notifications implements this interface
 * and registers itself in the NotificationCenter.
 * The console prints notifications. A GUI can show a popup instead.
 */
public interface NotificationListener {

    /** Called when a new notification happens. */
    void onNotification(AppNotification notification);
}
