package net.cmrgdx.server.packet;

import com.esotericsoftware.kryonet.Connection;

public class EncryptionEstablishedPacket extends Packet implements Encryptable {

    public EncryptionEstablishedPacket() {
        super();
    }

    @Override
    public EncryptionType getEncryptionType() {
        return EncryptionType.AES;
    }
}
