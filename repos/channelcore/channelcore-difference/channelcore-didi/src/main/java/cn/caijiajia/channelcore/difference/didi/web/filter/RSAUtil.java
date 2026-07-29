package cn.caijiajia.channelcore.difference.didi.web.filter;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.io.IOException;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class RSAUtil {
    private static final String RSA = "RSA";

    public static Map<String, String> getKeyPair(int keySize) throws NoSuchAlgorithmException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(keySize, new SecureRandom());
        KeyPair keyPair = generator.genKeyPair();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        Base64.Encoder encoder = Base64.getEncoder();
        Map<String, String> keyMap = new HashMap<String, String>();
        keyMap.put("publicKey", encoder.encodeToString(publicKey.getEncoded()));
        keyMap.put("privateKey", encoder.encodeToString(privateKey.getEncoded()));
        keyMap.put("algorithm", "RSA");
        return keyMap;
    }

    public static String encrypt(String keyStr, String originData) throws NoSuchPaddingException, IllegalBlockSizeException, InvalidKeySpecException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException, IOException {
        Base64.Decoder decoder = Base64.getDecoder();
        byte[] keyByte = decoder.decode(keyStr.replaceAll("---.{1,30}---", "").replaceAll(" ", ""));
        Key publicKey = KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyByte));
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(1, publicKey);
        String s = Base64.getEncoder().encodeToString(cipher.doFinal(originData.getBytes()));
        return s.replace("\n", "").replace("\r", "");
    }

    public static String decrypt(String keyStr, String data) throws NoSuchPaddingException, IllegalBlockSizeException, InvalidKeySpecException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException, IOException {
        Base64.Decoder decoder = Base64.getDecoder();
        byte[] keyByte = decoder.decode(keyStr.replaceAll("---.{1,30}---", ""));
        byte[] dataByte = decoder.decode(data);
        Key privateKey = KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(keyByte));
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(2, privateKey);
        return new String(cipher.doFinal(dataByte));
    }
}
