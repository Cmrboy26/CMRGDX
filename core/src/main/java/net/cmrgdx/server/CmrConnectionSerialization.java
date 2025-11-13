package net.cmrgdx.server;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.KryoException;
import com.esotericsoftware.kryo.io.ByteBufferInput;
import com.esotericsoftware.kryo.io.ByteBufferOutput;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.FrameworkMessage;
import com.esotericsoftware.kryonet.serialization.Serialization;
import net.cmrgdx.server.packet.Encryptable;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;

public class CmrConnectionSerialization implements Serialization {

    private final Kryo kryo;
    private final ByteBufferInput input;
    private final ByteBufferOutput output;

    public CmrConnectionSerialization() {
        this(new Kryo());
        this.kryo.setReferences(false);
        this.kryo.setRegistrationRequired(true);
    }

    public CmrConnectionSerialization(Kryo kryo) {
        this.kryo = kryo;

        this.kryo.register(FrameworkMessage.RegisterTCP.class);
        this.kryo.register(FrameworkMessage.RegisterUDP.class);
        this.kryo.register(FrameworkMessage.KeepAlive.class);
        this.kryo.register(FrameworkMessage.DiscoverHost.class);
        this.kryo.register(FrameworkMessage.Ping.class);

        this.input = new ByteBufferInput();
        this.output = new ByteBufferOutput();
    }

    public Kryo getKryo() {
        return kryo;
    }

    /*@Override
    public synchronized void write(Connection connection, ByteBuffer buffer,
                                   Object object) {
        try {
            output.setBuffer(buffer);
            kryo.getContext().put("connection", connection);

            ByteArrayOutputStream baos = new ByteArrayOutputStream() {
                @Override
                public void close() throws IOException {

                }
            };
            Output finalOutput = new Output(baos);
            kryo.writeClassAndObject(finalOutput, object);
            finalOutput.flush();
            baos.flush();
            baos.close();

            byte[] outputBytes = baos.toByteArray();

            output.writeInt(outputBytes.length);
            output.writeBytes(outputBytes);
            output.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public synchronized Object read(Connection connection, ByteBuffer buffer) {
        try {
            input.setBuffer(buffer);
            kryo.getContext().put("connection", connection);

            int length = input.readInt();
            byte[] readBytes = input.readBytes(length);

            ByteArrayInputStream bais = new ByteArrayInputStream(readBytes);
            Input finalInput = new Input(bais);

            Object readObject = kryo.readClassAndObject(finalInput);
            finalInput.close();
            bais.close();
            return readObject;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }*/

    @Override
    public synchronized void write(Connection connection, ByteBuffer buffer, Object object) {
        output.setBuffer(buffer);
        kryo.getContext().put("connection", connection);
        EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();

        if (object instanceof Encryptable && ((Encryptable) object).getEncryptionType() != Encryptable.EncryptionType.NONE) {
            Encryptable.EncryptionType type = ((Encryptable) object).getEncryptionType();
            output.writeByte(type.ordinal());

            try {
                // For AES we need to send IV first
                Cipher cipher;
                if (type == Encryptable.EncryptionType.AES) {
                    IvParameterSpec ivParameterSpec = EncryptionData.createIV();
                    byte[] ivBytes = ivParameterSpec.getIV();
                    output.writeByte(ivBytes.length);
                    output.write(ivBytes);
                    cipher = encryptionData.getAESCipher(Cipher.ENCRYPT_MODE, ivParameterSpec);
                } else { // RSA or other
                    cipher = encryptionData.getRSACipher(Cipher.ENCRYPT_MODE);
                }

                // Wrap Kryo Output in a no-close OutputStream so closing inner streams won't close the shared output.
                OutputStream noCloseOut = new FilterOutputStream(output) {
                    @Override
                    public void close() throws IOException {
                        // flush but do not close underlying Kryo Output
                        try {
                            flush();
                        } catch (Exception ignored) { }
                        // DO NOT call super.close()
                    }
                };

                // Use try-with-resources so CipherOutputStream.close() is invoked to write final cipher bytes.
                try (CipherOutputStream cos = new CipherOutputStream(noCloseOut, cipher);
                     Output encryptedOutput = new Output(cos)) {
                    kryo.writeClassAndObject(encryptedOutput, object);
                    encryptedOutput.flush();
                    // closing encryptedOutput will close cos which will call noCloseOut.close() (no-op)
                }
            } catch (InvalidKeyException | IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            output.writeByte(0);
            kryo.writeClassAndObject(output, object);
        }
        output.flush();
    }

    @Override
    public synchronized Object read(Connection connection, ByteBuffer buffer) {
        input.setBuffer(buffer);
        kryo.getContext().put("connection", connection);
        EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();

        int encryptionTypeOrdinal = input.readByte();
        Encryptable.EncryptionType encryptionType = Encryptable.EncryptionType.values()[encryptionTypeOrdinal];

        if (encryptionType != Encryptable.EncryptionType.NONE) {
            try {
                Cipher cipher;
                if (encryptionType == Encryptable.EncryptionType.AES) {
                    int ivByteLength = input.readByte();
                    byte[] ivBytes = input.readBytes(ivByteLength);
                    IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
                    cipher = encryptionData.getAESCipher(Cipher.DECRYPT_MODE, ivParameterSpec);
                } else { // RSA or other
                    cipher = encryptionData.getRSACipher(Cipher.DECRYPT_MODE);
                }

                // Wrap Kryo Input in a no-close InputStream so closing the cipher input doesn't close shared input.
                InputStream noCloseIn = new FilterInputStream(input) {
                    @Override
                    public void close() throws IOException {
                        // do not close underlying Kryo Input
                        try {
                            super.in = null; // help GC, but don't close underlying
                        } catch (Exception ignored) { }
                    }
                };

                try (CipherInputStream cis = new CipherInputStream(noCloseIn, cipher);
                     Input decryptedInput = new Input(cis)) {
                    Object obj = kryo.readClassAndObject(decryptedInput);
                    // decryptedInput.close() will close cis which won't close the underlying Kryo input
                    return obj;
                } catch (IOException ioe) {
                    throw new KryoException(ioe);
                }
            } catch (InvalidKeyException e) {
                throw new KryoException(e);
            }
        }

        // No encryption, read directly from shared input
        return kryo.readClassAndObject(input);
    }

    /*@Override
    public synchronized void write(Connection connection, ByteBuffer buffer,
                                   Object object) {
        output.setBuffer(buffer);
        kryo.getContext().put("connection", connection);
        EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();
        if (object instanceof Encryptable && ((Encryptable) object).getEncryptionType() != Encryptable.EncryptionType.NONE) {
            Encryptable.EncryptionType type = ((Encryptable) object).getEncryptionType();
            output.writeByte(type.ordinal());
            try {
                CipherOutputStream cos = null;
                switch (type) {
                    case RSA:
                        cos = new CipherOutputStream(output, encryptionData.getRSACipher(Cipher.ENCRYPT_MODE)) {
                            @Override
                            public void close() throws IOException {

                            }
                        };
                        break;
                    case AES:
                        IvParameterSpec ivParameterSpec = EncryptionData.createIV();
                        byte[] ivBytes = ivParameterSpec.getIV();
                        output.writeByte(ivBytes.length);
                        output.write(ivBytes);
                        cos = new CipherOutputStream(output, encryptionData.getAESCipher(Cipher.ENCRYPT_MODE, ivParameterSpec)) {
                            @Override
                            public void close() throws IOException {

                            }
                        };
                        break;
                }

                assert cos != null;
                Output encryptedOutput = new Output(cos);
                kryo.writeClassAndObject(encryptedOutput, object);
                encryptedOutput.flush();
                cos.flush();
            } catch (InvalidKeyException | IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            output.writeByte(0);
            kryo.writeClassAndObject(output, object);
        }
        output.flush();
    }

    @Override
    public synchronized Object read(Connection connection, ByteBuffer buffer) {
        input.setBuffer(buffer);
        kryo.getContext().put("connection", connection);
        EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();
        int encryptionTypeOrdinal = input.readByte();
        Encryptable.EncryptionType encryptionType = Encryptable.EncryptionType.values()[encryptionTypeOrdinal];
        if (encryptionType != Encryptable.EncryptionType.NONE) {
            // Encryption involved
            try {
                CipherInputStream cis = null;
                switch (encryptionType) {
                    case RSA:
                        cis = new CipherInputStream(input, encryptionData.getRSACipher(Cipher.DECRYPT_MODE)) {
                            @Override
                            public void close() throws IOException { }
                        };
                        break;
                    case AES:
                        int ivByteLength = input.readByte();
                        byte[] ivBytes = input.readBytes(ivByteLength);
                        IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
                        cis = new CipherInputStream(input, encryptionData.getAESCipher(Cipher.DECRYPT_MODE, ivParameterSpec)) {
                            @Override
                            public void close() throws IOException { }
                        };
                        break;
                }
                Input decryptedOutput = new Input(cis);
                kryo.readClassAndObject(decryptedOutput);
            } catch (InvalidKeyException e) {
                throw new KryoException(e);
            }
        } else {
            return kryo.readClassAndObject(input);
        }
        throw new KryoException("THIS SHOULD NOT GET HERE???");
    }*/

    @Override
    public void writeLength(ByteBuffer buffer, int length) {
        buffer.putInt(length);
    }

    @Override
    public int readLength(ByteBuffer buffer) {
        return buffer.getInt();
    }

    @Override
    public int getLengthLength() {
        return 4;
    }
}

