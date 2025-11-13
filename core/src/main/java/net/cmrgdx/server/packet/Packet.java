package net.cmrgdx.server.packet;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.serializers.FieldSerializer;
import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.server.EncryptionData;

import javax.crypto.spec.IvParameterSpec;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class Packet {

    private transient Connection sentFrom;

    protected Packet() {
        sentFrom = null;
    }

    public Connection getConnectionSource() {
        return sentFrom;
    }

    public static Packet received(Object object, Connection connection) {
        if (object instanceof Packet) {
            Packet packet = (Packet) object;
            packet.sentFrom = connection;
            return packet;
        }
        return null;
    }

    public static Packet packetize(Object object) {
        if (object instanceof Packet) {
            return (Packet) object;
        }
        return new EventPacket(object);
    }

}
