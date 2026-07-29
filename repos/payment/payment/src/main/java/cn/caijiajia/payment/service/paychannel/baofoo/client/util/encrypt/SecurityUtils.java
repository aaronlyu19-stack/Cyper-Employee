package cn.caijiajia.payment.service.paychannel.baofoo.client.util.encrypt;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Base64;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


/**
 * @author limingliang
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /***
     * MD5 加密
     */
    public static String MD5(String str) {
        if (str == null) {
            return null;
        }
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(str.getBytes(StandardCharsets.UTF_8));
            byte[] digest = md5.digest();
            StringBuilder hexString = new StringBuilder();
            String strTemp;
            for (byte b : digest) {
                strTemp = Integer.toHexString((b & 0x000000FF) | 0xFFFFFF00).substring(6);
                hexString.append(strTemp);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_HTTP_REQUEST_ERROR, e);
        }
    }

    // ==Base64加解密==================================================================

    /**
     * Base64加密
     */
    public static String base64Encode(String str) {
        return Base64.getEncoder().encodeToString(str.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 解密
     */
    public static String base64Decode(String str) {
        return new String(Base64.getDecoder().decode(str), StandardCharsets.UTF_8);
    }

    // ==Aes加解密==================================================================

    /**
     * aes解密-128位
     */
    public static String aesDecrypt(String encryptContent, String password) {
        if (StringUtils.isEmpty(password) || password.length() != 16) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, "密钥长度为16位");
        }
        try {
            String key = password;
            String iv = password;
            byte[] encrypted1 = hex2Bytes(encryptContent);
            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivspec = new IvParameterSpec(iv.getBytes());
            cipher.init(Cipher.DECRYPT_MODE, keyspec, ivspec);
            byte[] original = cipher.doFinal(encrypted1);
            return new String(original, "UTF-8").trim();
        } catch (Exception e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, "aes解密发生错误", e);
        }
    }

    /**
     * aes加密-128位
     */
    public static String aesEncrypt(String content, String key) {
        if (StringUtils.isEmpty(key) || key.length() != 16) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, "密钥长度为16位: " + key);
        }
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/NoPadding");
            int blockSize = cipher.getBlockSize();
            byte[] dataBytes = content.getBytes("utf-8");
            int plaintextLength = dataBytes.length;
            if (plaintextLength % blockSize != 0) {
                plaintextLength = plaintextLength + (blockSize - (plaintextLength % blockSize));
            }
            byte[] plaintext = new byte[plaintextLength];
            System.arraycopy(dataBytes, 0, plaintext, 0, dataBytes.length);
            SecretKeySpec keyspec = new SecretKeySpec(key.getBytes(), "AES");
            IvParameterSpec ivspec = new IvParameterSpec(key.getBytes());
            cipher.init(Cipher.ENCRYPT_MODE, keyspec, ivspec);
            byte[] encrypted = cipher.doFinal(plaintext);
            return byte2Hex(encrypted);
        } catch (InvalidKeyException | InvalidAlgorithmParameterException | IllegalBlockSizeException | BadPaddingException | NoSuchAlgorithmException | NoSuchPaddingException | UnsupportedEncodingException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, "key: " + key + ", content: " + content, e);
        }
    }

    /**
     * 将byte[] 转换成字符串
     */
    private static String byte2Hex(byte[] srcBytes) {
        StringBuilder builder = new StringBuilder();
        for (byte b : srcBytes) {
            String hexString = Integer.toHexString(0x00ff & b);
            builder.append(hexString.length() == 1 ? 0 : "").append(hexString);
        }
        return builder.toString();
    }

    /**
     * 将16进制字符串转为转换成字符串
     */
    private static byte[] hex2Bytes(String source) {
        byte[] sourceBytes = new byte[source.length() / 2];
        for (int i = 0; i < sourceBytes.length; i++) {
            sourceBytes[i] = (byte) Integer.parseInt(source.substring(i * 2, i * 2 + 2), 16);
        }
        return sourceBytes;
    }


    /**
     * sha1计算后进行16进制转换
     *
     * @param data 待计算的数据
     * @return 计算结果
     */
    public static String sha1X16(String data) {
        byte[] bytes = sha1(data.getBytes(StandardCharsets.UTF_8));
        return byte2Hex(bytes);
    }

    /**
     * sha1计算.
     *
     * @param data 待计算的数据
     * @return 计算结果
     */
    private static byte[] sha1(byte[] data) {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-1");
            md.reset();
            md.update(data);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.BAOFOOPAY_ENCRYPT_KEY_ERROR, e);
        }
    }
}
