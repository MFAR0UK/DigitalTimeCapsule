package dtc.core;

import dtc.model.Capsule;

/** Simple numbers for the dashboard: total, locked, ready, and opened. */
public record DashboardStats(int total, int locked, int readyToOpen, int opened,
                             Capsule nextUnlock) {

    /** A short text for the dashboard. */
    public String toText() {
        String next = (nextUnlock == null)
                ? "No locked capsules."
                : "Next unlock: " + nextUnlock.getTitle() + " at " + nextUnlock.getUnlockAt();
        return "Total: " + total
                + " | Locked: " + locked
                + " | Ready to Open: " + readyToOpen
                + " | Opened: " + opened + "\n" + next;
    }

}
