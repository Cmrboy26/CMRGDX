package net.cmrgdx.server.packet;

public interface Encryptable {

    public EncryptionType getEncryptionType();

    enum EncryptionType {
        NONE, RSA, AES
    }

}
