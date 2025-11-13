package net.cmrgdx.game;

import com.badlogic.gdx.utils.Logger;
import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.events.CmrEventListener;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.events.Events;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.ServerEvents;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.packet.EventPacket;
import net.cmrgdx.server.packet.Packet;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Manages interactions between player input and game logic.
 * For interactions between game logic and this, {@link net.cmrgdx.events.EventHandler}s
 * will be heavily used.
 * For player input interactions, extensions of this class will need to
 *
 */

public abstract class GameCore<P extends GameProcessor<?>> implements GameCommunicator {

    /**
     * Any -> determined by the game
     */
    public static final String GAME_PROFILE = Events.DEFAULT_PROFILE;
    /**
     * Float -> called when server update loop occurs
     */
    public static final String LOOP_PROFILE = "loop";

    protected EventHandler coreEvents;
    protected Kryo kryo;

    public GameCore(Kryo kryo) {
        this.kryo = kryo;
        coreEvents = new EventHandler("Server");
        coreEvents.setLogLevel(Logger.DEBUG);
    }

    @Override
    public void update(float delta) {
        // Activate all update listeners
        coreEvents.fire(delta, LOOP_PROFILE);
    }

    @Override
    public Kryo getKryo() {
        return kryo;
    }

    public EventHandler getEventHandler() {
        return coreEvents;
    }

    public <T> void onEvent(CmrEventListener<T> listener, Class<T> eventClass) {
        coreEvents.subscribe(listener, eventClass, GAME_PROFILE);
    }

    public void onMessage(Runnable runnable, String message) {
        coreEvents.onMessage(runnable, message, GAME_PROFILE);
    }

    public void sendOne(Object object, Connection connection) {
        send(object);
    }

    public void sendAll(Object object) {
        send(object);
    }

    public void sendExcept(Object object, Connection exceptConnection) {
        send(object);
    }

    public void sendMany(Object object, Connection...connections) {
        send(object);
    }

    public void onPlayerMessage(Consumer<Connection> consumer, String targetString) {
        coreEvents.onMessage(() -> {
            consumer.accept(null);
        }, targetString);
    }

    public <T> void onPlayerEvent(BiConsumer<T, Connection> consumer, Class<T> eventClass) {
        coreEvents.subscribe(event -> {
            consumer.accept(event, null);
        }, eventClass);
    }

    /**
     * Adds an event listener that will be called in the
     * {@link GameCore#update(float)} method.
     * @param eventListener
     */
    public void addUpdateProcessor(CmrEventListener<Float> eventListener) {
        coreEvents.subscribe(eventListener, Float.class, LOOP_PROFILE);
    }

}
