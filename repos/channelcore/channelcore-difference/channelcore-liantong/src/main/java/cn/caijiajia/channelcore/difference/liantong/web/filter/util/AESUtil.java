package cn.caijiajia.channelcore.difference.liantong.web.filter.util;

import org.apache.xmlbeans.impl.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;

/**
 * 
 * @author renlei
 *
 */
public class AESUtil {
    public static final String CHAR_ENCODING = "UTF-8";
    public static final String AES = "AES";
    public static final String AES_ALGORITHM = "AES/ECB/PKCS5Padding";

    /**
     * @Description: 加密方法
     * @param data
     *            需要加密的内容
     * @param key
     *            加密密码
     * @return byte[]
     * @throws
     */
    private static byte[] encrypt(byte[] data, byte[] key) {
        if (key.length != 16) {
            throw new RuntimeException("Invalid AES key length (must be 16 bytes)");
        }
        try {
            SecretKeySpec secretKey = new SecretKeySpec(key, AES);
            SecretKeySpec seckey = new SecretKeySpec(secretKey.getEncoded(), AES);
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);// 创建密码器
            cipher.init(Cipher.ENCRYPT_MODE, seckey);// 初始化
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("encrypt fail!", e);
        }
    }

    /**
     * @Description: 解密方法
     * @param data
     *            待解密内容
     * @param key
     *            解密密钥
     * @return byte[]
     * @throws
     */
    private static byte[] decrypt(byte[] data, byte[] key) {
        if (key.length != 16) {
            throw new RuntimeException("Invalid AES key length (must be 16 bytes)");
        }
        try {
            SecretKeySpec secretKey = new SecretKeySpec(key, AES);
            SecretKeySpec seckey = new SecretKeySpec(secretKey.getEncoded(), AES);
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);// 创建密码器
            cipher.init(Cipher.DECRYPT_MODE, seckey);// 初始化
            return cipher.doFinal(data);
        } catch (Exception e) {
            throw new RuntimeException("decrypt fail!", e);
        }
    }

    /**
     * 加密，输出Base64密文
     * 
     * @param data
     * @param key
     * @return
     */
    public static String encryptBase64(String data, String key) {
        try {
            byte[] valueByte = encrypt(data.getBytes(CHAR_ENCODING), key.getBytes(CHAR_ENCODING));
            return new String(Base64.encode(valueByte));
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("encrypt fail!", e);
        }
    }
    
    /**
     * 解密，输入Base64密文
     * 
     * @param data
     * @param key
     * @return
     */
    public static String decryptBase64(String data, String key) {
        try {
            byte[] valueByte = decrypt(Base64.decode(data.getBytes()), key.getBytes(CHAR_ENCODING));
            return new String(valueByte, CHAR_ENCODING);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("decrypt fail!", e);
        }
    }
    
    public static void main(String[] args) {
        String aesKey = "4c0aaf2d89ca6cfd";

//        String value = "{\"message\":\"获取资产匹配信息成功\",\"timestamp\":1483346062323,\"error\":0,\"discriptionList\":[{\"subTitle\":\"\",\"title\":\"获取资产匹配信息成功\",\"list\":[{\"capitalType\":1,\"createTime\":\"2016-12-26\",\"capitalId\":\"50953\",\"matchedAmount\":\"11.81\",\"code\":\"ZC148168390335728uja\"},{\"capitalType\":1,\"createTime\":\"2016-12-15\",\"capitalId\":\"22616\",\"matchedAmount\":\"3774.67\",\"code\":\"ZC1481779089707GVcNJ\"},{\"capitalType\":1,\"createTime\":\"2016-12-14\",\"capitalId\":\"19756\",\"matchedAmount\":\"20.00\",\"code\":\"ZC14812540098728krVX\"},{\"capitalType\":99,\"createTime\":\"2017-01-02\",\"matchedAmount\":\"20042.40\",\"code\":\"\",\"borrowerName\":\"\"}]}]}";
//        value = "zBkew2nDo4CmrczMz1G6Vw==";
//        String data = encryptBase64(value, aesKey);
//        System.out.println(data);
        
        String dedata = encryptBase64("18518570889", aesKey);
        System.out.println(dedata);
    }
}
