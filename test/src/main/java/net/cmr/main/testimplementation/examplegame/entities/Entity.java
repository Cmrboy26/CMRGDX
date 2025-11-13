package net.cmr.main.testimplementation.examplegame.entities;

import com.badlogic.gdx.math.Vector2;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmrgdx.util.UUIDShortener;

import java.util.UUID;

public abstract class Entity {

    private transient EntityHandler entityHandler;
    private UUID uuid;
    private Vector2 position;
    private Vector2 velocity;

    public Entity() {
        uuid = UUID.randomUUID();
        position = new Vector2();
        velocity = new Vector2();
    }

    public void update(float delta) {
        this.position.add(getReadOnlyVelocity().scl(delta));
    }

    /**
     * Used to update state between client and server.
     */
    protected void setDirty() {
        if (entityHandler != null) {
            entityHandler.setDirty(this);
        }
    }

    protected boolean isCoreSide() {
        return entityHandler != null && entityHandler.isCoreSide();
    }

    public Vector2 getReadOnlyPosition() {
        return position.cpy();
    }

    public void setPosition(Vector2 position) {
        this.position = position;
        setDirty();
    }

    public UUID getUUID() {
        return uuid;
    }

    /**
     * Used when added to an EntityHandler
     * @param handler
     */
    public void setEntityHandler(EntityHandler handler) {
        entityHandler = handler;
    }

    protected EntityHandler getEntityHandler() {
        return entityHandler;
    }

    protected void remove() {
        if (entityHandler != null) {
            entityHandler.removeEntity(this);
        }
    }

    public Vector2 getReadOnlyVelocity() {
        return velocity.cpy();
    }

    public void setVelocity(Vector2 velocity, boolean dirty) {
        this.velocity = velocity;
        if (dirty) {
            setDirty();
        }
    }

    @Override
    public String toString() {
        return "Entity{" +
            "uuid=" + UUIDShortener.shorten(uuid) +
            ", position=" + position +
            ", velocity=" + velocity +
            '}';
    }
}
