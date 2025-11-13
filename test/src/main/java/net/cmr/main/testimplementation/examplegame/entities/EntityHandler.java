package net.cmr.main.testimplementation.examplegame.entities;

import com.badlogic.gdx.graphics.g2d.Batch;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.game.LocalGameCore;
import net.cmrgdx.screen.SuppliedScreen;
import net.cmr.main.testimplementation.TestApp;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class EntityHandler {

    private EventHandler events;
    private Map<UUID, Entity> entities;
    private boolean isCoreSide;

    public static final String HANDLER_PROFILE = "handler_profile";

    public EntityHandler(EventHandler connectorHandler, boolean isCoreSide) {
        this.isCoreSide = isCoreSide;
        this.events = connectorHandler;
        this.entities = new ConcurrentHashMap<>();
    }

    public Entity getEntity(UUID uuid) {
        return entities.get(uuid);
    }

    public void addEntity(Entity entity, SuppliedScreen<TestApp> gameScreen) {
        if (entity instanceof Renderable) {
            ((Renderable) entity).renderInit(gameScreen);
        }
        addEntity(entity);
    }

    public void addEntity(Entity entity) {
        entity.setEntityHandler(this);
        entities.put(entity.getUUID(), entity);
        events.fire(new EntityEvent(EntityEvent.EntityStatus.ADDED, entity), HANDLER_PROFILE);
    }

    public void updateEntity(Entity entity, SuppliedScreen<TestApp> gameScreen) {
        if (entity instanceof Renderable) {
            ((Renderable) entity).renderInit(gameScreen);
        }
        updateEntity(entity);
    }

    public void updateEntity(Entity entity) {
        entity.setEntityHandler(this);
        entities.put(entity.getUUID(), entity);
    }

    public void removeEntity(Entity entity) {
        entities.remove(entity.getUUID());
        events.fire(new EntityEvent(EntityEvent.EntityStatus.REMOVED, entity), HANDLER_PROFILE);
    }

    public void setDirty(Entity entity) {
        events.fire(new EntityEvent(EntityEvent.EntityStatus.DIRTY, entity), HANDLER_PROFILE);
    }

    public void onEntityEvent(Consumer<Entity> onEvent, EntityEvent.EntityStatus status) {
        events.subscribe(event -> {
            if (event.getEntityStatus() == status) {
                onEvent.accept(event.getEntity());
            }
        }, EntityEvent.class, HANDLER_PROFILE);
    }

    public Collection<Entity> createSnapshot() {
        return new HashSet<>(entities.values());
    }

    public void update(float delta) {
        Collection<Entity> entitySnapshot = createSnapshot();
        for (Entity entity : entitySnapshot) {
            entity.update(delta);
        }
    }

    public void render(Batch batch) {
        Collection<Entity> entitySnapshot = createSnapshot();
        for (Entity entity : entitySnapshot) {
            if (entity instanceof Renderable) {
                ((Renderable) entity).render(batch);
            }
        }
    }

    public boolean isCoreSide() {
        return isCoreSide;
    }

}
