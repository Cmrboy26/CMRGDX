package net.cmrgdx.server.packet;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;

public class AESKeyExchangePacket extends Packet implements Encryptable {

    private SecretKey secretKey;

    public AESKeyExchangePacket(SecretKey secretKey) {
        super();
        this.secretKey = secretKey;
    }

    public AESKeyExchangePacket() {
        super();
    }

    public SecretKey getSecretKey() {
        return secretKey;
    }

    @Override
    public EncryptionType getEncryptionType() {
        return EncryptionType.RSA;
    }

    public static class AESKeyExchangePacketSerializer extends Serializer<AESKeyExchangePacket> {

        @Override
        public void write(Kryo kryo, Output output, AESKeyExchangePacket object) {
            byte[] secretKeyBytes = object.secretKey.getEncoded();
            output.writeInt(secretKeyBytes.length);
            output.write(secretKeyBytes);
        }

        @Override
        public AESKeyExchangePacket read(Kryo kryo, Input input, Class<? extends AESKeyExchangePacket> type) {
            int secretKeyLength = input.readInt();
            byte[] secretKeyBytes = input.readBytes(secretKeyLength);
            SecretKey secretKey = secretKeyFromBytes(secretKeyBytes);

            return new AESKeyExchangePacket(secretKey);
        }

        public static SecretKey secretKeyFromBytes(byte[] secretKeyBytes) {
            return new SecretKeySpec(secretKeyBytes, "AES");
        }

    }
}
