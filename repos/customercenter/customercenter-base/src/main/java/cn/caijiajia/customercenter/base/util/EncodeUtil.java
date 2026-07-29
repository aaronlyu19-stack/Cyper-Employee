package cn.caijiajia.customercenter.base.util;

import lombok.SneakyThrows;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 编码加密类
 *
 * @author 林选伟
 * @date 2024-04-15
 */
public class EncodeUtil {

    /**
     * 进行SHA256哈希
     *
     * @param str 明文
     * @return SHA256哈希编码
     */
    public static String encodeSHA256String(String str) throws NoSuchAlgorithmException, UnsupportedEncodingException {
        MessageDigest messageDigest;
        messageDigest = MessageDigest.getInstance("SHA-256");
        messageDigest.update(str.getBytes(StandardCharsets.UTF_8));
        return byte2Hex(messageDigest.digest());
    }

    /**
     * 进行SHA512哈希
     *
     * @param str 明文
     * @return SHA512哈希编码
     */
    @SneakyThrows
    public static String encodeSHA512String(String str) {
        MessageDigest messageDigest;
        messageDigest = MessageDigest.getInstance("SHA-512");
        messageDigest.update(str.getBytes(StandardCharsets.UTF_8));
        return byte2Hex(messageDigest.digest());

    }

    /**
     * 将byte转为16进制
     *
     * @param bytes 原文
     * @return 十六进制密文
     */
    private static String byte2Hex(byte[] bytes) {
        StringBuilder stringBuffer = new StringBuilder();
        String temp = null;
        for (byte aByte : bytes) {
            temp = Integer.toHexString(aByte & 0xFF);
            if (temp.length() == 1) {
                //1得到一位的进行补0操作
                stringBuffer.append("0");
            }
            stringBuffer.append(temp);
        }
        return stringBuffer.toString();
    }
}
