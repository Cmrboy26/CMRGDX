package net.cmrgdx.events;

import com.badlogic.gdx.utils.ObjectMap;

import java.util.PriorityQueue;

/**
 * {@link EventHandler} that allows for events to be scheduled
 * in terms of in-game time instead of system time.
 * An internal elapsed time clock is updated when
 * {@link GameEventHandler#updateGame(float, String)} is
 * called.
 */
public class GameEventHandler extends EventHandler {

    // Update scheduled events are performed after the internal timer exceeds a certain time
    // This will be typically used for inside a game that can be paused
    // The internal timer is incremented according to {@link Events#update(float)} where delta
    // is the amount of time passed in the game.
    private final Object gameUpdateScheduleLock = new Object();
    private PriorityQueue<QueuedEventFire<?>> gameUpdateScheduledEvents;
    private ObjectMap<String, Double> elapsedGameTimeMap;

    public GameEventHandler(String loggerName) {
        super(loggerName);
        gameUpdateScheduledEvents = new PriorityQueue<>();
        elapsedGameTimeMap = new ObjectMap<>();
    }

    public <E> void gameFireLater(E event, float secondsFromNow, String profile) {
        synchronized (systemTimeScheduleLock) {
            double time = secondsFromNow + elapsedGameTimeMap.get(profile, 0d);
            QueuedEventFire<E> eventFire = new QueuedEventFire<E>(time, event, profile);
            gameUpdateScheduledEvents.add(eventFire);
        }
    }

    public void updateGame(float gameDelta, String profile) {
        if (gameDelta == 0) {
            return;
        }
        synchronized (gameUpdateScheduleLock) {
            double internalGameTime = elapsedGameTimeMap.get(profile, 0d) + gameDelta;
            elapsedGameTimeMap.put(profile, internalGameTime);
            while (!gameUpdateScheduledEvents.isEmpty()) {
                QueuedEventFire<?> eventFire = gameUpdateScheduledEvents.peek();
                if (eventFire.gameTime <= internalGameTime) {
                    gameUpdateScheduledEvents.poll();
                    fire(eventFire.event, eventFire.profile);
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
    }

    @Override
    public void clear() {
        super.clear();
        synchronized (systemTimeScheduleLock) {
            systemTimeScheduledEvents.clear();
            gameUpdateScheduledEvents.clear();
        }
    }
}
