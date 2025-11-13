package net.cmrgdx.game;

import com.badlogic.gdx.utils.Logger;
import com.esotericsoftware.kryo.Kryo;
import net.cmrgdx.events.CmrEventListener;
import net.cmrgdx.events.EventHandler;
import net.cmrgdx.server.ServerGameCore;

import static net.cmrgdx.game.GameCore.LOOP_PROFILE;

/**
 * Translates information sent from {@link GameCore}
 * into {@link net.cmrgdx.events.EventHandler} fires
 * that can be subscribed to by the client.
 * In addition, requests to the {@link GameCore} can
 * be processed and sent to the corresponding GameCore
 */
public abstract class GameProcessor<C extends GameCore<?>> implements GameCommunicator {

    protected EventHandler processorEvents;
    protected Kryo kryo;

    public GameProcessor(Kryo kryo) {
        this.kryo = kryo;
        processorEvents = new EventHandler("Client");
        processorEvents.setLogLevel(Logger.DEBUG);
    }

    public EventHandler getEventHandler() {
        return processorEvents;
    }


    @Override
    public void update(float delta) {
        getEventHandler().fire(delta, LOOP_PROFILE);
    }

    /**
     * Adds an event listener that will be called in the
     * {@link GameProcessor#update(float)} method.
     * @param eventListener
     */
    public void addUpdateProcessor(CmrEventListener<Float> eventListener) {
        getEventHandler().subscribe(eventListener, Float.class, LOOP_PROFILE);
    }

    @Override
    public Kryo getKryo() {
        return kryo;
    }
}
