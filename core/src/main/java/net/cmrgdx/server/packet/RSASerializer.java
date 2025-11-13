package net.cmrgdx.server.packet;

import com.badlogic.gdx.utils.Json;
import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryo.serializers.BlowfishSerializer;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.serialization.Serialization;
import net.cmrgdx.server.EncryptionData;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.nio.ByteBuffer;

@Deprecated
public class RSASerializer<T> /*extends Serializer<T>*/ {
//
//    private Serializer<T> serializer;
//
//    public RSASerializer(Serializer<T> serializer) {
//        this.serializer = serializer;
//    }
//
//    @Override
//    public void write(Kryo kryo, Output output, T object) {
//
//    }
//
//    @Override
//    public T read(Kryo kryo, Input input, Class<? extends T> type) {
//        return null;
//    }
//
//    /*@Override
//    public void write(Kryo kryo, Output output, T object) {
//        Connection connection = (Connection) kryo.getContext().get("connection");
//        EncryptionData data = (EncryptionData) connection.getArbitraryData();
//
//        CipherOutputStream cipherStream = new CipherOutputStream(output, data.getRSAWriteCipher());
//        Output cipherOutput = new Output(cipherStream) {
//            @Override
//            public void close() throws KryoException {
//
//            }
//        };
//        serializer.write(kryo, cipherOutput, object);
//        cipherOutput.flush();
//        try {
//            cipherStream.close();
//        } catch (IOException ex) {
//            throw new KryoException(ex);
//        }
//    }
//
//    @Override
//    public T read(Kryo kryo, Input input, Class<? extends T> type) {
//        Connection connection = (Connection) kryo.getContext().get("connection");
//        EncryptionData data = (EncryptionData) connection.getArbitraryData();
//
//        Cipher cipher = data.getRSAReadCipher();
//        CipherInputStream cipherInput = new CipherInputStream(input, cipher);
//        return serializer.read(kryo, new Input(cipherInput), type);
//    }*/

}
