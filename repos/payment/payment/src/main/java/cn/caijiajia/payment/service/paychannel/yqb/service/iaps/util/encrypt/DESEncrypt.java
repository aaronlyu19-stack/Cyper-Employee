package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util.encrypt;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.*;
import javax.crypto.spec.DESedeKeySpec;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;

/**
 * @author liMingLiang
 * @date 2019-01-11
 */
@Slf4j
public class DESEncrypt {

    private static final PayLog PAY_LOG = PayLog.of(log);

    /**
     * 密钥算法
     */
    private static final String KEY_ALGORITHM = "DESede";

    /**
     * 加密入口
     */
    public static String encrypt(String data, String key) {
        byte[] crypt;
        try {
            crypt = encrypt(data.getBytes(), key.getBytes());
            return new String(Hex.encodeHex(crypt)).toUpperCase();
        } catch (Exception e) {
            PAY_LOG.error(e, "平安壹钱包DESEncrypt加密失败");
            throw new CjjServerException(e);
        }
    }

    /**
     * 解密入口
     */
    public static String decrypt(String data, String key) {
        byte[] bSrc;
        try {
            bSrc = Hex.decodeHex(data.toCharArray());
            byte[] crypt = decrypt(bSrc, key.getBytes());
            return new String(crypt);
        } catch (Exception e) {
            PAY_LOG.error(e, "平安壹钱包DESEncrypt解密失败");
            throw new CjjServerException(e);
        }
    }

    /**
     * 转换密钥
     *
     * @param key 二进制密钥
     * @return KEY 密钥
     */
    private static Key toKey(byte[] key) throws InvalidKeyException, NoSuchAlgorithmException, InvalidKeySpecException {
        DESedeKeySpec dks = new DESedeKeySpec(key);
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(KEY_ALGORITHM);
        return keyFactory.generateSecret(dks);
    }


    /**
     * 解密
     *
     * @param data 待解密数据
     * @param key  密钥
     * @return byte[]  解密数据
     */
    private static byte[] decrypt(byte[] data, byte[] key) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeySpecException, InvalidKeyException, BadPaddingException, IllegalBlockSizeException {
        Key k = toKey(key);
        Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, k);
        return cipher.doFinal(data);
    }


    /**
     * 加密
     *
     * @param data 待加密数据
     * @param key  密钥
     * @return byte[]  加密数据
     */
    private static byte[] encrypt(byte[] data, byte[] key) throws NoSuchAlgorithmException, InvalidKeyException, InvalidKeySpecException, NoSuchPaddingException, BadPaddingException, IllegalBlockSizeException {
        Key k = toKey(key);
        Cipher cipher = Cipher.getInstance("DESede/ECB/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, k);
        return cipher.doFinal(data);
    }
}

