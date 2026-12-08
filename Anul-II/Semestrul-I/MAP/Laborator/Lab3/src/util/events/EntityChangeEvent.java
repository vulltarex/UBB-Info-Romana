package util.events;

import domain.Entity;

/** Describes a change of one entity: what happened (ADD, UPDATE, DELETE) and to which entity. */
public class EntityChangeEvent implements Event {
    private final ChangeEventType type;
    private final Entity<?> data;

    /**
     * Creates a change event.
     * @param type the kind of change
     * @param data the entity that changed
     */
    public EntityChangeEvent(ChangeEventType type, Entity<?> data) {
        this.type = type;
        this.data = data;
    }

    /**
     * Returns the kind of change.
     * @return ADD, UPDATE or DELETE
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * Returns the entity that changed.
     * @return the changed entity
     */
    public Entity<?> getData() {
        return data;
    }
}
