package net.cmrgdx.server.layers;

import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.EncryptionData;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.ServerGameProcessor;
import net.cmrgdx.server.packet.AESKeyExchangePacket;
import net.cmrgdx.server.packet.EncryptionEstablishedPacket;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.InvalidKeyException;

public class AESSecurityLayer extends AbstractSecurityLayer {
    @Override
    public Class<? extends AbstractSecurityLayer> doAfter() {
        return RSASecurityLayer.class;
    }

    @Override
    public void onBegin(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection) {
        SecretKey secretKey = EncryptionData.createAESKey();
        EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();
        try {
            encryptionData.setAESKey(secretKey);
        } catch (InvalidKeyException e) {
            throw new RuntimeException(e);
        }
        layers.addPacketListener(connection, aesPacket -> {

            try {
                encryptionData.getAESCipher(Cipher.ENCRYPT_MODE, EncryptionData.createIV());
                encryptionData.getAESCipher(Cipher.DECRYPT_MODE, EncryptionData.createIV());
            } catch (InvalidKeyException e) {
                throw new RuntimeException(e);
            }

            layerComplete(layers, connection);
        }, EncryptionEstablishedPacket.class);
        // Encrypted transit by Kryo with RSA beforehand
        layers.sendPacket(new AESKeyExchangePacket(secretKey), connection);
    }

    @Override
    public void onFinish(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection) {

    }

    public static void addAESAuthenticationProcessor(ServerGameProcessor processor) {
        processor.getEventHandler().subscribe(aesPacket -> {
            EncryptionData data = (EncryptionData) processor.getClient().getArbitraryData();
            SecretKey secretKey = aesPacket.getSecretKey();
            try {
                data.setAESKey(secretKey);
                data.getAESCipher(Cipher.ENCRYPT_MODE, EncryptionData.createIV());
                data.getAESCipher(Cipher.DECRYPT_MODE, EncryptionData.createIV());
            } catch (InvalidKeyException e) {
                throw new RuntimeException(e);
            }
            processor.send(new EncryptionEstablishedPacket());
        }, AESKeyExchangePacket.class, ServerGameCore.PACKET_PROFILE);
    }

}
