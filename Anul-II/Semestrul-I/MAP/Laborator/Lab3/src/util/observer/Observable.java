package util.observer;

import util.events.Event;

/**
 * Subject from the Observer pattern: keeps a list of observers and notifies them of every change.
 * @param <E> the type of event it sends
 */
public interface Observable<E extends Event> {
    /**
     * Subscribes an observer.
     * @param observer the observer to notify from now on
     */
    void addObserver(Observer<E> observer);

    /**
     * Unsubscribes an observer.
     * @param observer the observer to stop notifying
     */
    void removeObserver(Observer<E> observer);

    /**
     * Notifies all subscribed observers.
     * @param event what changed
     */
    void notifyObservers(E event);
}
