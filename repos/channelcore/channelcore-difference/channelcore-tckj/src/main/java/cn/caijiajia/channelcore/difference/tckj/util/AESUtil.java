/**
 *
 */
package cn.caijiajia.channelcore.difference.tckj.util;

import cn.caijiajia.channelcore.difference.tckj.constants.EncryptConstant;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.RandomStringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class AESUtil {

    /**
     * 生成AES加密所需Key的算法
     */
    private static final String AES_ALGORITHM = "AES";
    /**
     * 加解密算法/工作模式/填充方式,Java6.0支持PKCS5Padding填充方式,BouncyCastle支持PKCS7Padding填充方式
     */
    private static final String AES_PADDING = "AES/CBC/PKCS5Padding";

    public static String generateAesKey(int length) {
        return RandomStringUtils.randomAlphanumeric(length);
    }

    /***
     * AES加密
     * @param content 待加密内容
     * @param aesKey 密钥
     * @return
     */
    public static String encrypt(String content, String aesKey) throws Exception {
        // 默认使用U8编码
        return encrypt(content, aesKey, EncryptConstant.DEFAULT_CHARSET);
    }

    /***
     * AES加密
     *
     * @param content 待加密内容
     * @param aesKey 密钥
     * @param encoding 编码
     * @return
     */
    public static String encrypt(String content, String aesKey, String encoding) throws Exception {
        IvParameterSpec zeroIv = new IvParameterSpec(aesKey.getBytes());
        SecretKeySpec key = new SecretKeySpec(aesKey.getBytes(encoding), AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance(AES_PADDING);// 创建密码器
        byte[] byteContent = content.getBytes(encoding);
        cipher.init(Cipher.ENCRYPT_MODE, key, zeroIv);// 初始化
        // 加密
        byte[] result = cipher.doFinal(byteContent);
        // 转换16进制字符串后返回
        return Base64.encodeBase64String(result);
    }

    /***
     * AES解密，输入密文16进制字符串,默认使用U8编码
     *
     * @param cipherText
     * @param aesKey
     * @return
     */
    public static String decrypt(String cipherText, String aesKey) throws Exception {
        // 将16进制的密文转换为byte类型
        byte[] cipherTextByte = Base64.decodeBase64(cipherText);
        if (cipherTextByte == null) {
            return null;
        }
        // 默认使用U8编码返回原字符串
        return decrypt(cipherTextByte, aesKey, EncryptConstant.DEFAULT_CHARSET);
    }

    /***
     * AES解密，输入为byte数组,默认使用U8编码
     * @param cipherTextByte 加密内容
     * @param aesKey 密钥
     * @return
     */
    public static String decrypt(byte[] cipherTextByte, String aesKey) throws Exception {
        //默认使用U8编码返回原字符串
        return decrypt(cipherTextByte, aesKey, EncryptConstant.DEFAULT_CHARSET);
    }

    /***
     * AES解密，输入为byte数组,可以指定编码
     * @param cipherTextByte 加密内容
     * @param aesKey 密钥
     * @param encoding 编码
     * @return
     */
    public static String decrypt(byte[] cipherTextByte, String aesKey, String encoding) throws Exception {
        IvParameterSpec zeroIv = new IvParameterSpec(aesKey.getBytes(EncryptConstant.DEFAULT_CHARSET));
        SecretKeySpec key = new SecretKeySpec(aesKey.getBytes(encoding), AES_ALGORITHM);
        Cipher cipher = Cipher.getInstance(AES_PADDING);// 创建密码器
        cipher.init(Cipher.DECRYPT_MODE, key, zeroIv);// 初始化
        byte[] result = cipher.doFinal(cipherTextByte);
        return new String(result, encoding);
    }
}
