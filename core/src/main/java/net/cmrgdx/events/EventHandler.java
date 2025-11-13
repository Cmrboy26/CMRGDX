package net.cmrgdx.events;

import com.badlogic.gdx.utils.*;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Generic event bus.
 * Asynchronous support
 */
public class EventHandler {

    protected Logger logger;
    protected final Object iterateLock = new Object();
    protected IdentityMap<CmrEventListener<?>, ObjectSet<String>> profileMap;
    // Stored as array to allow for ordered calling of event listeners
    protected ObjectMap<Class<?>, Array<CmrEventListener<?>>> classListenerMap;

    protected final Object systemTimeScheduleLock = new Object();
    // Absolute scheduled events are performed when a certain nanoTime is exceeded
    protected PriorityQueue<QueuedEventFire<?>> systemTimeScheduledEvents;

    protected final Object removeLock = new Object();
    protected ObjectSet<Runnable> queuedRemoveSet;

    public EventHandler(String loggerName) {
        logger = new Logger(loggerName, Logger.DEBUG);
        profileMap = new IdentityMap<>();
        classListenerMap = new ObjectMap<>();
        queuedRemoveSet = new ObjectSet<>();
        systemTimeScheduledEvents = new PriorityQueue<>();
    }

    // TODO: Create a cool visualization tool that draws connections between subscriptions and firings

    /**
     * Listens for a String object fired via {@link Events#fire}.
     * @param runnable action to perform when specific message is found
     * @param message exact message to listen for
     * @param profiles optional profiles to listen on, default is found at
     * {@link Events#DEFAULT_PROFILE}
     */
    public CmrEventListener<String> onMessage(Runnable runnable, @Nonnull String message, String...profiles) {
        return onMessage(runnable, message, false, profiles);
    }

    /**
     * Listens for a String object fired via {@link Events#fire}.
     * @param runnable action to perform when specific message is found
     * @param message exact message to listen for
     * @param removeAfter whether or not to automatically remove the listener
     *                    when the exact message is found.
     * @param profiles optional profiles to listen on, default is found at
     * {@link Events#DEFAULT_PROFILE}
     */
    public CmrEventListener<String> onMessage(Runnable runnable, @Nonnull String message,
                                                     boolean removeAfter, String...profiles) {
        Objects.requireNonNull(runnable);
        Objects.requireNonNull(message);
        CmrEventListener<String> listener;
        if (removeAfter) {
            listener = new CompletableCmrEventListener<String>(String.class, profiles) {
                @Override
                public void apply(String event) {
                    if (message.equals(event)) {
                        runnable.run();
                        setComplete();
                    }
                }
            };
        } else {
            listener = event -> {
                if (message.equals(event)) {
                    runnable.run();
                }
            };
        }
        subscribe(listener, String.class, profiles);
        return listener;
    }

    /**
     * Adds an {@link CmrEventListener} to the global event dispatcher
     * on the specified profiles.
     * @param listener event listener, handling what occurs when the
     *                 event object is called
     * @param listenClass class object for the class to listen for
     * @param profiles optional profiles to listen on, default is found at
     * {@link Events#DEFAULT_PROFILE}
     * @param <E> event class being subscribed to.
     */
    public <E> void subscribe(CmrEventListener<E> listener, Class<E> listenClass, String...profiles) {
        ObjectSet<String> profileArray = new ObjectSet<>(2);
        if (profiles == null || profiles.length == 0) {
            profileArray.add(Events.DEFAULT_PROFILE);
        } else {
            profileArray.addAll(profiles);
        }
        synchronized (iterateLock) {
            profileMap.put(listener, profileArray);
            Array<CmrEventListener<?>> classListenerSet = classListenerMap.get(listenClass);
            if (classListenerSet == null) {
                classListenerSet = new Array<>();
                classListenerMap.put(listenClass, classListenerSet);
            }
            if (!classListenerSet.contains(listener, true)) {
                classListenerSet.add(listener);
                logger.debug(String.format("Subscribed to class \"%s\"", listenClass.getName()));
            }
        }
    }

    /**
     * Removes a specific {@link CmrEventListener} object from the
     * global event dispatcher for the specified profiles.
     *
     * @param listener event listener instance to remove
     * @param listenClass class being listened for by the event listener
     * @param profiles profiles to remove the listener from.
     *                 If no profiles are specified, the listener will be removed
     *                 from every profile assigned.
     * @param <E> event class subscribed to by the target {@link CmrEventListener}
     */
    public <E> void unsubscribe(CmrEventListener<E> listener, Class<E> listenClass, String...profiles) {
        if (Thread.holdsLock(iterateLock)) {
            synchronized (removeLock) {
                queuedRemoveSet.add(() -> {
                    unsubscribe(listener, listenClass, profiles);
                });
            }
            return;
        }
        synchronized (iterateLock) {
            ObjectSet<String> subscribedProfiles = profileMap.get(listener);
            if (subscribedProfiles == null) {
                return;
            }
            if (profiles != null) {
                if (profiles.length != 0) {
                    for (String profile : profiles) {
                        subscribedProfiles.remove(profile);
                    }
                } else {
                    subscribedProfiles.clear();
                }
            }

            if (subscribedProfiles.size == 0) {
                profileMap.remove(listener);
                Array<CmrEventListener<?>> listeners = classListenerMap.get(listenClass);
                if (listeners != null) {
                    listeners.removeValue(listener, true);
                    logger.debug(String.format("Unsubscribed from class \"%s\"", listenClass.getName()));
                }
            } else {
                assert profiles != null;
                logger.debug(String.format("Unsubscribed from class \"%s\" for profiles %s",
                    listenClass.getName(), String.join(", ", profiles).trim()));
            }
        }
    }

    /**
     * Fires an event on all specified profiles.
     * @param event event object to fire with
     * @param profiles profiles to fire the event on.
     * @param <E> event class
     * @see Events#fire(Object, String)
     */
    public <E> void fire(E event, String...profiles) {
        for (String profile : profiles) {
            fire(event, profile);
        }
    }

    /**
     * Fires an event on the default profile.
     * @param event event object to fire with
     * @param <E> event class
     * @see Events#fire(Object, String)
     * @see Events#DEFAULT_PROFILE
     */
    public <E> void fire(E event) {
        fire(event, Events.DEFAULT_PROFILE);
    }

    /**
     * Fires an event for all {@link CmrEventListener} on the specified
     * profile.
     * @param event event object to pass to all applied listeners
     * @param profile profile to fire the event on
     * @param <E> event class
     */
    @SuppressWarnings("unchecked")
    public <E> void fire(E event, String profile) {
        Objects.requireNonNull(event);
        Class<E> eventClass = (Class<E>) event.getClass();

        Array<CmrEventListener<?>> snapshot;
        Array<ObjectSet<String>> profilesSnapshot;
        synchronized (iterateLock) {
            Array<CmrEventListener<?>> listeners = classListenerMap.get(eventClass);
            if (listeners == null) return;
            snapshot = new Array<>();
            profilesSnapshot = new Array<>();
            for (CmrEventListener<?> listener : listeners) {
                snapshot.add(listener);
                profilesSnapshot.add(profileMap.get(listener));
            }
        }

        // TODO: Remove
        if (!"loop".equals(profile)) {
            logger.debug(String.format("Firing event \"%s\" in profile \"%s\"...", event, profile));
        }
        for (int i = 0; i < snapshot.size; i++) {
            CmrEventListener<E> eventListener = (CmrEventListener<E>) snapshot.get(i);
            ObjectSet<String> profiles = profilesSnapshot.get(i);
            if (profiles.contains(profile)) {
                try {
                    eventListener.callListener(event);
                } catch (Exception ex) {
                    logger.error("Listener threw exception", ex);
                }
            }
        }

        // Remove queued events
        while (!queuedRemoveSet.isEmpty()) {
            ObjectSet<Runnable> queuedRemoveSnapshot;
            synchronized (removeLock) {
                queuedRemoveSnapshot = new ObjectSet<>(queuedRemoveSet);
            }
            for (Runnable unsubscribeAction : queuedRemoveSnapshot) {
                unsubscribeAction.run();
            }
            synchronized (removeLock) {
                for (Runnable runnable : queuedRemoveSnapshot) {
                    queuedRemoveSet.remove(runnable);
                }
            }
        }
    }

    /**
     * Fires scheduled events.
     */
    public void update() {
        Array<QueuedEventFire<?>> toFire = new Array<>();
        synchronized (systemTimeScheduleLock) {
            while (!systemTimeScheduledEvents.isEmpty()) {
                QueuedEventFire<?> eventFire = systemTimeScheduledEvents.peek();
                if (eventFire.nanoTime <= System.nanoTime()) {
                    toFire.add(systemTimeScheduledEvents.poll());
                } else {
                    break;
                }
            }
        }
        for (QueuedEventFire<?> eventFire : toFire) {
            fire(eventFire.event, eventFire.profile);
        }
    }

    public void clear() {
        synchronized (removeLock) {
            queuedRemoveSet.clear();
        }
        synchronized (iterateLock) {
            profileMap.clear();
            classListenerMap.clear();
        }
    }

    public <E> void fireLater(E event, float secondsFromNow, String profile) {
        fireLater(event, System.nanoTime() + (long) (secondsFromNow * 1_000_000_000L), profile);
    }

    public <E> void fireLater(E event, long eventNanoTime, String profile) {
        QueuedEventFire<E> eventFire = new QueuedEventFire<E>(eventNanoTime, event, profile);
        synchronized (systemTimeScheduleLock) {
            systemTimeScheduledEvents.add(eventFire);
        }
    }

    /**
     * @see Logger#NONE
     * @see Logger#ERROR
     * @see Logger#INFO
     * @see Logger#DEBUG
     * @param logLevel
     */
    public void setLogLevel(int logLevel) {
        logger.setLevel(logLevel);
    }

    protected static class QueuedEventFire<E> implements Comparable<QueuedEventFire<?>> {
        E event;
        String profile;
        @Null
        long nanoTime = -1;
        @Null double gameTime = -1;
        boolean isGameTime;

        QueuedEventFire(long nanoTime, E event, String profile) {
            this.nanoTime = nanoTime;
            this.event = event;
            this.profile = profile;
            this.isGameTime = false;
        }

        QueuedEventFire(double gameTime, E event, String profile) {
            this.gameTime = gameTime;
            this.event = event;
            this.profile = profile;
            this.isGameTime = true;
        }

        @Override
        public int compareTo(QueuedEventFire<?> o) {
            if (isGameTime != o.isGameTime) {
                throw new IllegalStateException("Cannot compare game-time and nano-time events");
            }
            return isGameTime ? Double.compare(this.gameTime, o.gameTime)
                : Long.compare(this.nanoTime, o.nanoTime);
        }
    }

}
