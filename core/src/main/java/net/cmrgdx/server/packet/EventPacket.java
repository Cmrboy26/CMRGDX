package net.cmrgdx.server.packet;

import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Connection;

public class EventPacket extends Packet implements Encryptable {

    private Object eventObject;

    public EventPacket(Object eventObject) {
        super();
        this.eventObject = eventObject;
    }

    public Object getEventObject() {
        return eventObject;
    }

    public boolean isType(Class<?> clazz) {
        return ClassReflection.isInstance(clazz, eventObject);
    }

    @SuppressWarnings("unchecked")
    public <T> T getAs(Class<T> clazz) {
        return (T) eventObject;
    }

    @Override
    public String toString() {
        return String.format("EventPacket[%s]", eventObject);
    }

    public static class EventPacketSerializer extends Serializer<EventPacket> {

        @Override
        public void write(Kryo kryo, Output output, EventPacket object) {
            kryo.writeClassAndObject(output, object.eventObject);
        }

        @Override
        public EventPacket read(Kryo kryo, Input input, Class<? extends EventPacket> type) {
            return new EventPacket(kryo.readClassAndObject(input));
        }

    }

    @Override
    public EncryptionType getEncryptionType() {
        // TODO IMPLEMENT
        return EncryptionType.NONE;
    }

}
