package net.cmrgdx.server.packet;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.server.EncryptionData;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.NullCipher;
import javax.crypto.spec.IvParameterSpec;
import java.io.IOException;
import java.util.Arrays;
import java.util.Base64;

@Deprecated
public class AESSerializer<T> /*extends Serializer<T>*/ {

//    private Serializer<T> serializer;
//
//    public AESSerializer(Serializer<T> serializer) {
//        this.serializer = serializer;
//    }
//
//    /*@Override
//    public void write(Kryo kryo, Output output, T object) {
//        Connection connection = (Connection) kryo.getContext().get("connection");
//        EncryptionData data = (EncryptionData) connection.getArbitraryData();
//
//        if (data == null) throw new KryoException("No encryption data for connection");
//
//        IvParameterSpec newIv = EncryptionData.createIV();
//        output.writeBytes(newIv.getIV());
//
//        Cipher cipher = getCipher(Cipher.ENCRYPT_MODE, data, newIv);
//        CipherOutputStream cipherStream = new CipherOutputStream(output, cipher);
//        Output cipherOutput = new Output(cipherStream) {
//            @Override
//            public void close () throws KryoException {
//                // Don't allow the CipherOutputStream to close the output.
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
//        if (data == null) throw new KryoException("No encryption data for connection");
//
//        byte[] ivBytes = input.readBytes(16);
//        IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
//
//        Cipher cipher = getCipher(Cipher.DECRYPT_MODE, data, ivParameterSpec);
//        CipherInputStream cipherInput = new CipherInputStream(input, cipher);
//        return serializer.read(kryo, new Input(cipherInput), type);
//    }*/
//
//    /*@Override
//    public void write(Kryo kryo, Output output, T object) {
//        Connection connection = (Connection) kryo.getContext().get("connection");
//        EncryptionData data = (EncryptionData) connection.getArbitraryData();
//        if (data == null) throw new KryoException("No encryption data for connection");
//
//        try {
//            // Serialize the object to bytes
//            Output tmpOut = new Output(4096, -1);
//            serializer.write(kryo, tmpOut, object);
//            tmpOut.flush();
//            byte[] plainBytes = tmpOut.toBytes();
//
//            // Generate a unique IV for this packet
//            IvParameterSpec iv = EncryptionData.createIV();
//
//            // Encrypt the serialized bytes
//            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//            cipher.init(Cipher.ENCRYPT_MODE, data.getAESKey(), iv);
//            byte[] encrypted = cipher.doFinal(plainBytes);
//
//            // Combine IV + ciphertext into a single byte array
//            byte[] packet = new byte[iv.getIV().length + encrypted.length];
//            System.arraycopy(iv.getIV(), 0, packet, 0, iv.getIV().length);
//            System.arraycopy(encrypted, 0, packet, iv.getIV().length, encrypted.length);
//
//            // Write the entire packet as a Kryo object
//            output.writeInt(packet.length, true);
//            output.writeBytes(packet);
//
//            // Debug logging
//            System.out.println("AES W: " + Base64.getEncoder().encodeToString(data.getAESKey().getEncoded())
//                + " IV: " + Base64.getEncoder().encodeToString(iv.getIV())
//                + " Len: " + encrypted.length);
//
//        } catch (Exception e) {
//            throw new KryoException(e);
//        }
//    }
//
//    @Override
//    public T read(Kryo kryo, Input input, Class<? extends T> type) {
//        Connection connection = (Connection) kryo.getContext().get("connection");
//        EncryptionData data = (EncryptionData) connection.getArbitraryData();
//        if (data == null) throw new KryoException("No encryption data for connection");
//
//        try {
//            // Read the entire packet length
//            int packetLength = input.readInt(true);
//            byte[] packet = input.readBytes(packetLength);
//
//            // Extract IV + ciphertext
//            byte[] ivBytes = Arrays.copyOfRange(packet, 0, 16);
//            byte[] encrypted = Arrays.copyOfRange(packet, 16, packet.length);
//            IvParameterSpec iv = new IvParameterSpec(ivBytes);
//
//            // Decrypt
//            Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding");
//            cipher.init(Cipher.DECRYPT_MODE, data.getAESKey(), iv);
//            byte[] decrypted = cipher.doFinal(encrypted);
//
//            // Deserialize object from decrypted bytes
//            T object = serializer.read(kryo, new Input(decrypted), type);
//
//            // Debug logging
//            System.out.println("AES R: " + Base64.getEncoder().encodeToString(data.getAESKey().getEncoded())
//                + " IV: " + Base64.getEncoder().encodeToString(ivBytes)
//                + " Len: " + encrypted.length);
//
//            return object;
//
//        } catch (Exception e) {
//            throw new KryoException(e);
//        }
//    }
//
//    private Cipher getCipher(int opmode, EncryptionData data, IvParameterSpec param) {
//        try {
//            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
//            cipher.init(opmode, data.getAESKey(), param);
//            return cipher;
//        } catch (Exception ex) {
//            throw new KryoException(ex);
//        }
//    }

}
