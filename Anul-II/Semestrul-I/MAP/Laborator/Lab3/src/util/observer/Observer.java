package util.observer;

import util.events.Event;

/**
 * Observer from the Observer pattern: it is notified by the subject it subscribed to.
 * @param <E> the type of event it receives
 */
@FunctionalInterface
public interface Observer<E extends Event> {
    /**
     * Called by the subject after its state changed.
     * @param event what changed
     */
    void update(E event);
}
