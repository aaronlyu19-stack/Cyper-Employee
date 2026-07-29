package cn.caijiajia.fundcore.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * 加解密工具类
 *
 * @Author wangjingyuan
 * @Date 2019-04-09 10:11
 * @Version 1.0
 **/
@Slf4j
public class DigitalSignatureUtil {

    private static final String CIPHER_ALGORITHM = "MD5withRSA";

    /**
     * 加密算法
     */
    private static final String RSA_ALGORITHM = "RSA";

    /**
     * 字符集编码格式
     */
    private static final String CHARSET_NAME = "UTF-8";

    /**
     * 还呗私钥
     */
    private static String privateKeyStr = null;

    /**
     * 粤财公钥
     */
    private static String publicKeyStr = null;

    /**
     * 对发送报文内容进行加密
     *
     * @param content 报文内容
     * @return 加密后的报文内容
     */
    public static String encrypt(String content) throws Exception {
        PrivateKey privateKey = getPrivateKey(privateKeyStr);
        Signature signature = Signature.getInstance(CIPHER_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(content.getBytes(CHARSET_NAME));
        byte[] signs = signature.sign();
        return Base64.encodeBase64String(signs);
    }

    /**
     * 验证签名是否正确
     *
     * @param unSignData 未加密的内容
     * @param sign       签名内容
     * @return 签名是否验证通过
     */
    public static boolean decrypt(String unSignData, String sign) throws Exception {
        PublicKey publicKey = getPublicKey(publicKeyStr);
        Signature signature = Signature.getInstance(CIPHER_ALGORITHM);
        signature.initVerify(publicKey);
        signature.update(unSignData.getBytes(CHARSET_NAME));
        return signature.verify(Base64.decodeBase64(sign));
    }


    /**
     * 将字符串转换为私钥
     *
     * @param key 字符串类型的私钥
     * @return 转换后的私钥
     * @throws Exception 私钥转换过程中的异常
     */
    private static PrivateKey getPrivateKey(String key) throws Exception {
        byte[] keyBytes = Base64.decodeBase64(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
        return privateKey;
    }

    /**
     * 将字符串转换为公钥
     *
     * @param key 字符串类型的公钥
     * @return 转换后的公钥
     * @throws Exception 公钥转换过程中的异常
     */
    private static PublicKey getPublicKey(String key) throws Exception {
        byte[] keyBytes = Base64.decodeBase64(key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(RSA_ALGORITHM);
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        return publicKey;
    }
}
