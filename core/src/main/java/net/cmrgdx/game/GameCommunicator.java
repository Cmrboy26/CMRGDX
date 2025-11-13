package net.cmrgdx.game;

import com.esotericsoftware.kryo.Kryo;
import net.cmrgdx.events.CmrEventListener;

import java.io.Serializable;

/**
 * Shared methods between {@link GameCore} and {@link GameProcessor}
 */
public interface GameCommunicator {
    void send(Object object);
    void receive(Object object);
    void update(float delta);
    Kryo getKryo();

    public static <C extends GameCore<P>, P extends GameProcessor<C>> void coreSentConnect(C gameCore, P processor) {

    }

    // TODO: add a method that shares event objects between two event handler objects
}
