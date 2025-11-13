package net.cmrgdx.server.layers;

import com.esotericsoftware.kryonet.Connection;
import net.cmrgdx.server.CmrConnection;
import net.cmrgdx.server.EncryptionData;
import net.cmrgdx.server.ServerGameCore;
import net.cmrgdx.server.ServerGameProcessor;
import net.cmrgdx.server.packet.RSAKeyExchangePacket;

import javax.crypto.Cipher;
import java.security.InvalidKeyException;
import java.security.KeyPair;

public class RSASecurityLayer extends AbstractSecurityLayer {
    @Override
    public Class<? extends AbstractSecurityLayer> doAfter() {
        return null;
    }

    @Override
    public void onBegin(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection) {
        layers.addPacketListener(connection, rsaPacket -> {
            EncryptionData encryptionData = (EncryptionData) connection.getArbitraryData();
            try {
                encryptionData.setRSAWriteKey(rsaPacket.getPublicKey());
                // Test if the Ciphers load
                encryptionData.getRSACipher(Cipher.ENCRYPT_MODE);

                layerComplete(layers, connection);
            } catch (InvalidKeyException | NullPointerException e) {
                e.printStackTrace();
                layers.stopSecurityLayers(connection);
            }
        }, RSAKeyExchangePacket.class);
        layers.sendPacket(new RSAKeyExchangePacket(), connection);
    }

    @Override
    public void onFinish(SecurityLayers layers, ServerGameCore serverGameCore, CmrConnection connection) {

    }

    public static void addRSAAuthenticationProcessor(ServerGameProcessor processor) {
        processor.getEventHandler().subscribe(rsaPacket -> {
            EncryptionData data = (EncryptionData) processor.getClient().getArbitraryData();
            KeyPair pair = EncryptionData.createRSAKeyPair();
            try {
                data.setRSAWriteKey(pair.getPublic());
                data.setRSAReadKey(pair.getPrivate());
                // Test if the Ciphers load
                data.getRSACipher(Cipher.ENCRYPT_MODE);
                data.getRSACipher(Cipher.DECRYPT_MODE);
            } catch (InvalidKeyException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            RSAKeyExchangePacket keyExchangePacket = new RSAKeyExchangePacket(pair.getPublic());
            processor.send(keyExchangePacket);
        }, RSAKeyExchangePacket.class, ServerGameCore.PACKET_PROFILE);
    }


}
