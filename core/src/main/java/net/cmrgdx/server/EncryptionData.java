package net.cmrgdx.server;

import javax.crypto.*;
import javax.crypto.spec.IvParameterSpec;
import java.security.*;
import java.util.Base64;

// Stored as arbitrary data for connection
public class EncryptionData {

    public static final int RSA_KEY_SIZE = 2048;
    public static final int AES_KEY_SIZE = 128;

    private PrivateKey rsaReadKey;
    private PublicKey rsaWriteKey;

    private SecretKey secretKey;

    public EncryptionData() {

    }

    public Cipher getAESCipher(int encryptionMode, IvParameterSpec ivParameterSpec) throws InvalidKeyException {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(encryptionMode, secretKey, ivParameterSpec);
            //System.out.println("AES Cypher Key " + Base64.getEncoder().encodeToString(secretKey.getEncoded()) + " : "+Base64.getEncoder().encodeToString(ivParameterSpec.getIV()));
            return cipher;
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidAlgorithmParameterException e) {
            throw new RuntimeException(e);
        }
    }

    public Cipher getRSACipher(int encryptionMode) throws InvalidKeyException{
        if (encryptionMode != Cipher.ENCRYPT_MODE && encryptionMode != Cipher.DECRYPT_MODE) {
            throw new IllegalArgumentException("Only ENCRYPT_MODE and DECRYPT_MODE allowed");
        }
        if (encryptionMode == Cipher.ENCRYPT_MODE && rsaWriteKey == null) {
            throw new IllegalArgumentException("RSA public key not found.");
        }
        if (encryptionMode == Cipher.DECRYPT_MODE && rsaReadKey == null) {
            throw new IllegalArgumentException("RSA private key not found.");
        }
        try {
            Cipher cipher = Cipher.getInstance("RSA");
            cipher.init(encryptionMode, encryptionMode == Cipher.ENCRYPT_MODE ? rsaWriteKey : rsaReadKey);
            return cipher;
        } catch (NoSuchPaddingException | NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public void setRSAReadKey(PrivateKey rsaReadKey) {
        this.rsaReadKey = rsaReadKey;
    }

    public void setRSAWriteKey(PublicKey rsaPublicKey) {
        this.rsaWriteKey = rsaPublicKey;
    }

    public void setAESKey(SecretKey secretKey) throws InvalidKeyException {
        this.secretKey = secretKey;
    }

    public SecretKey getAESKey() {
        return secretKey;
    }

    /*public Cipher getRSAWriteCipher() {
        if (rsaWriteCipher == null) {
            return new NullCipher();
        }
        return rsaWriteCipher;
    }

    public Cipher getRSAReadCipher() {
        if (rsaReadCipher == null) {
            return new NullCipher();
        }
        return rsaReadCipher;
    }*/

    // Generators

    public static KeyPair createRSAKeyPair() {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(RSA_KEY_SIZE);
            KeyPair keyPair = keyGen.generateKeyPair();
            return keyPair;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static SecretKey createAESKey() {
        try {
            KeyGenerator keyGen = KeyGenerator.getInstance("AES");
            keyGen.init(AES_KEY_SIZE);
            SecretKey secretKey = keyGen.generateKey();
            return secretKey;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static IvParameterSpec createIV() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return new IvParameterSpec(iv);
    }

}
