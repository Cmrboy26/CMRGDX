package net.cmrgdx.server.packet;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.Serializer;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;

public class RSAKeyExchangePacket extends Packet {

    private PublicKey publicKey;

    public RSAKeyExchangePacket(PublicKey publicKey) {
        super();
        this.publicKey = publicKey;
    }

    // Used to initiate the RSA request on the client side
    public RSAKeyExchangePacket() {
        super();
    }

    public PublicKey getPublicKey() {
        return publicKey;
    }

    public static class RSAKeyExchangePacketSerializer extends Serializer<RSAKeyExchangePacket> {

        @Override
        public void write(Kryo kryo, Output output, RSAKeyExchangePacket object) {
            if (object.publicKey == null) {
                output.writeInt(-1);
                return;
            }
            byte[] encoded = object.publicKey.getEncoded();
            output.writeInt(encoded.length);
            output.write(encoded);
        }

        @Override
        public RSAKeyExchangePacket read(Kryo kryo, Input input, Class<? extends RSAKeyExchangePacket> type) {
            int length = input.readInt();
            if (length == -1) {
                return new RSAKeyExchangePacket();
            }
            byte[] encoded = input.readBytes(length);

            try {
                KeyFactory keyFactory = KeyFactory.getInstance("RSA");
                X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encoded);
                PublicKey decodedPublicKey = keyFactory.generatePublic(keySpec);
                return new RSAKeyExchangePacket(decodedPublicKey);
            } catch (Exception e) {
                throw new RuntimeException("Could not decode RSA key", e);
            }
        }

    }

}
