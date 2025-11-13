package net.cmrgdx.game;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Output;
import net.cmrgdx.kryo.SerializeClone;

public class LocalGameProcessor extends GameProcessor<LocalGameCore> {

    private LocalGameCore localGameCore;

    private Output output;

    public LocalGameProcessor(LocalGameCore localGameCore, Kryo kryo) {
        super(kryo);
        this.localGameCore = localGameCore;
        this.kryo = kryo;
    }

    @Override
    public void send(Object object) {
        localGameCore.receive(SerializeClone.clone(object, kryo));
    }

    @Override
    public void receive(Object object) {
        getEventHandler().fire(object);
    }

    @Override
    public void update(float delta) {
        super.update(delta);
    }
}
