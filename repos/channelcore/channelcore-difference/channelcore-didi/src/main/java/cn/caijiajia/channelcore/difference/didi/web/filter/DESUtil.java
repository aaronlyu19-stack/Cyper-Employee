package cn.caijiajia.channelcore.difference.didi.web.filter;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class DESUtil {
    private static final String AES = "AES";

    private static final String RSA = "RSA";

    private static final String SHA_MD = "SHA-1";

    private static final String SIGN_ALGORITHM = "SHA1WithRSA";

    public static String encrypt(String algorithm, String key, String bizContent) throws Exception {
        if ("RSA".equals(algorithm))
            return RSAUtil.encrypt(key, bizContent);
        if ("AES".equals(algorithm))
            return AESUtil.encrypt(key, bizContent);
        return null;
    }

    public static String decrypt(String algorithm, String key, String encryptedData) throws Exception {
        if ("RSA".equals(algorithm))
            return RSAUtil.decrypt(key, encryptedData);
        if ("AES".equals(algorithm))
            return AESUtil.decrypt(key, encryptedData);
        return null;
    }

    public static String sign(String privateKey, String bizContent) throws Exception {
        Base64.Decoder decoder = Base64.getDecoder();
        Base64.Encoder encoder = Base64.getEncoder();
        bizContent = URLEncoder.encode(bizContent, "UTF-8");
        byte[] keyByte = decoder.decode(privateKey.replaceAll("---.{1,30}---", ""));
        RSAPrivateKey key = (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(keyByte));
        Signature signature = Signature.getInstance("SHA1WithRSA");
        signature.initSign(key);
        signature.update(bizContent.getBytes());
        return URLEncoder.encode(encoder.encodeToString(signature.sign()));
    }

    public static boolean verifySign(String publicKey, String digitSign, String bizContent) throws Exception {
        Base64.Decoder decoder = Base64.getDecoder();
        bizContent = URLEncoder.encode(bizContent, "UTF-8");
        byte[] byteSign = decoder.decode(URLDecoder.decode(digitSign, "UTF-8"));
        byte[] keyByte = decoder.decode(publicKey.replaceAll("---.{1,30}---", ""));
        RSAPublicKey key = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyByte));
        Signature verifySignature = Signature.getInstance("SHA1WithRSA");
        verifySignature.initVerify(key);
        verifySignature.update(bizContent.getBytes());
        return verifySignature.verify(byteSign);
    }
}
