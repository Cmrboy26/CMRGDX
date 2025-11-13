package net.cmr.main.testimplementation.examplegame.entities;

public class EntityEvent {

    public enum EntityStatus {
        ADDED,
        REMOVED,
        DIRTY
    }

    private EntityStatus entityStatus;
    private Entity entity;

    public EntityEvent(EntityStatus entityStatus, Entity entity) {
        this.entityStatus = entityStatus;
        this.entity = entity;
    }

    private EntityEvent() { }

    public EntityStatus getEntityStatus() {
        return entityStatus;
    }

    public Entity getEntity() {
        return entity;
    }

    @Override
    public String toString() {
        return "EntityEvent{" +
            "entityStatus=" + entityStatus +
            ", entity=" + entity +
            '}';
    }
}
