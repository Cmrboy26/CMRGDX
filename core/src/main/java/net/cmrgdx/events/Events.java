package net.cmrgdx.events;

import com.badlogic.gdx.utils.*;

import javax.annotation.Nonnull;
import java.math.BigDecimal;
import java.util.Iterator;
import java.util.Objects;
import java.util.PriorityQueue;

/**
 * A global event dispatcher, where {@link CmrEventListener}s can {@link Events#subscribe}
 * to listen for events {@link Events#fire}ed throughout the program.
 */
public class Events {

    public static final String DEFAULT_PROFILE = "default";

    private static EventHandler handler;

    /**
     * Allows for
     */
    public static void initialize(EventHandler handler) {
        if (Events.handler == null) {
            Events.handler = handler;
        }
    }

    public static void initialize() {
        if (handler == null) {
            handler = new EventHandler("GlobalEvents");
        }
    }

    public static CmrEventListener<String> onMessage(Runnable runnable, @Nonnull String message, String...profiles) {
        initialize();
        return handler.onMessage(runnable, message, profiles);
    }

    public static CmrEventListener<String> onMessage(Runnable runnable, @Nonnull String message,
                                                     boolean removeAfter, String...profiles) {
        initialize();
        return handler.onMessage(runnable, message, removeAfter, profiles);
    }

    public static <E> void subscribe(CmrEventListener<E> listener, Class<E> listenClass, String...profiles) {
        initialize();
        handler.subscribe(listener, listenClass, profiles);
    }

    public static <E> void unsubscribe(CmrEventListener<E> listener, Class<E> listenClass, String[] profiles) {
        initialize();
        handler.unsubscribe(listener, listenClass, profiles);
    }

    public static <E> void fire(E event, String...profiles) {
        initialize();
        handler.fire(event, profiles);
    }

    public static <E> void fire(E event) {
        initialize();
        handler.fire(event);
    }

    @SuppressWarnings("unchecked")
    public static <E> void fire(E event, String profile) {
        initialize();
        handler.fire(event, profile);
    }

    public static void clear() {
        initialize();
        handler.clear();
    }


    public static void update() {
        initialize();
        handler.update();
    }

    /*public static void updateGame(float gameDelta, String profile) {
        synchronized (gameUpdateScheduleLock) {
            double internalGameTime = elapsedGameTimeMap.get(profile, 0d) + gameDelta;
            elapsedGameTimeMap.put(profile, internalGameTime);
            while (!gameUpdateScheduledEvents.isEmpty()) {
                QueuedEventFire<?> eventFire = gameUpdateScheduledEvents.peek();
                if (eventFire.gameTime <= internalGameTime) {
                    gameUpdateScheduledEvents.poll();
                    Events.fire(eventFire.event, eventFire.profile);
                } else {
                    break;
                }
            }
        }
    }

    public void resetGameTime(String profile) {
        synchronized (gameUpdateScheduleLock) {
            elapsedGameTimeMap.put(profile, 0d);
            gameUpdateScheduledEvents.removeIf(next -> next.profile.equals(profile));
        }
    }*/

    public static void setLogLevel(int logLevel) {
        initialize();
        handler.setLogLevel(logLevel);
    }

}
