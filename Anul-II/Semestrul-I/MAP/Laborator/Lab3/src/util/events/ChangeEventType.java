package util.events;

/** Kind of change made by a service. */
public enum ChangeEventType {
    /** An entity was added. */
    ADD,
    /** An entity was modified. */
    UPDATE,
    /** An entity was removed. */
    DELETE
}
