package cn.caijiajia.channelcore.difference.jingdong.web.filter.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * DES 定向加解密工具
 *
 * @author Wang Weiwei / email : wangweiwei12@jd.com
 * @version 1.3.0
 * @since 2018/11/15
 */
public class DesSecurityManager {

    private static final String DES = "DES";
    private static final String UTF8 = "UTF-8";
    /**
     * SDK 会在启动时自动注入该秘钥，请勿手动更改
     * */
    public static String key;

    /**
     * Description 根据键值进行加密
     * 请使用该方法作为DES 加密的主方法
     *
     * @param origin 原始报文
     * @return BASE64编码的加密后的密文
     */
    public static String encrypt(String origin) throws Exception {
        byte[] bt = encrypt(origin.getBytes(UTF8), format(key));
        String strs = Base64.getEncoder().encodeToString(bt);
        return strs;
    }

    /**
     * Description 根据键值进行解密
     *
     * @param cryptograph BASE64编码的原始密文字符串
     * @return
     */
    public static String decrypt(String cryptograph) throws Exception {
        if (cryptograph == null)
            return null;
        Base64.Decoder decoder = Base64.getDecoder();
        byte[] buf = decoder.decode(cryptograph);
        byte[] bt = decrypt(buf, format(key));
        return new String(bt, UTF8);
    }

    /**
     * Description 根据键值进行加密
     *
     * @return
     */
    public static String encrypt(byte[] bytes, String key) throws Exception {
        byte[] bt = encrypt(bytes, format(key));
        String strs = Base64.getEncoder().encodeToString(bt);
        return strs;
    }


    /**
     * Description 根据键值进行加密
     *
     * @return
     */
    public static byte[] encrypt(byte[] data, byte[] key) throws Exception {
        // 生成一个可信任的随机数源
        SecureRandom sr = new SecureRandom();

        // 从原始密钥数据创建DESKeySpec对象
        DESKeySpec dks = new DESKeySpec(key);

        // 创建一个密钥工厂，然后用它把DESKeySpec转换成SecretKey对象
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(DES);
        SecretKey securekey = keyFactory.generateSecret(dks);

        // Cipher对象实际完成加密操作
        Cipher cipher = Cipher.getInstance(DES);

        // 用密钥初始化Cipher对象
        cipher.init(Cipher.ENCRYPT_MODE, securekey, sr);

        return cipher.doFinal(data);
    }

    /**
     * Description 根据键值进行解密
     *
     * @return
     */
    public static byte[] decrypt(byte[] data, byte[] key) throws Exception {
        // 生成一个可信任的随机数源
        SecureRandom sr = new SecureRandom();

        // 从原始密钥数据创建DESKeySpec对象
        DESKeySpec dks = new DESKeySpec(key);

        // 创建一个密钥工厂，然后用它把DESKeySpec转换成SecretKey对象
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance(DES);
        SecretKey securekey = keyFactory.generateSecret(dks);

        // Cipher对象实际完成解密操作
        Cipher cipher = Cipher.getInstance(DES);

        // 用密钥初始化Cipher对象
        cipher.init(Cipher.DECRYPT_MODE, securekey, sr);

        return cipher.doFinal(data);
    }

    /**
     * 将字符串格式化为>=8字节长度的字节数组，不足补0
     *
     * @return
     */
    public static byte[] format(String str) throws Exception {
        byte[] bt = str.getBytes("UTF-8");
        if (bt.length < 8) {
            byte[] btnew = new byte[8];
            for (int i = 0; i < bt.length; i++) {
                btnew[i] = bt[i];
            }
            for (int i = bt.length; i < 8; i++) {
                btnew[i] = 0;
            }
            return btnew;
        }
        return bt;
    }
}
