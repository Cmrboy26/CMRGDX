package net.cmrgdx.game;

import com.esotericsoftware.kryo.Kryo;
import net.cmrgdx.kryo.SerializeClone;

/**
 * Game core used specifically for local (non-multiplayer games)
 */
public class LocalGameCore extends GameCore<LocalGameProcessor> {

    private LocalGameProcessor localGameProcessor;

    public LocalGameCore(Kryo kryo) {
        super(kryo);
    }

    public void initialize(LocalGameProcessor localGameProcessor) {
        this.localGameProcessor = localGameProcessor;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
    }

    @Override
    public void send(Object object) {
        localGameProcessor.receive(SerializeClone.clone(object, kryo));
    }

    @Override
    public void receive(Object object) {
        coreEvents.fire(object);
    }
}
