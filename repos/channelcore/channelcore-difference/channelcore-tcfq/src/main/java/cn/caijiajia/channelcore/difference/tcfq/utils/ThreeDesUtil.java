package cn.caijiajia.channelcore.difference.tcfq.utils;


import cn.hutool.core.codec.Base64;

import java.io.UnsupportedEncodingException;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;


/**
 * 3des加解密工具
 *
 * @author wangtaotao
 */
public class ThreeDesUtil {
    private static final String Algorithm = "DESede";

    public ThreeDesUtil() {
    }

    public static String encryptModeString(byte[] src, String key) throws Exception {
        return Base64.encode(encryptMode(src, key));
    }

    public static byte[] encryptMode(byte[] src, String key) throws Exception {
        SecretKey deskey = new SecretKeySpec(build3DesKey(key), "DESede");
        Cipher c1 = Cipher.getInstance("DESede");
        c1.init(1, deskey);
        return c1.doFinal(src);
    }

    public static String decryptModeString(byte[] src, String key) throws Exception {
        return new String(decryptMode(Base64.decode(src), key), "UTF-8");
    }

    public static String decryptModeString(byte[] src, String key, String encode) throws Exception {
        return new String(decryptMode(Base64.decode(src), key), encode);
    }

    public static byte[] decryptMode(byte[] src, String key) throws Exception {
        SecretKey deskey = new SecretKeySpec(build3DesKey(key), "DESede");
        Cipher c1 = Cipher.getInstance("DESede");
        c1.init(2, deskey);
        return c1.doFinal(src);
    }

    public static byte[] build3DesKey(String keyStr) throws UnsupportedEncodingException {
        byte[] key = new byte[24];
        byte[] temp = keyStr.getBytes("UTF-8");
        if (key.length > temp.length) {
            System.arraycopy(temp, 0, key, 0, temp.length);
        } else {
            System.arraycopy(temp, 0, key, 0, key.length);
        }

        return key;
    }
}
