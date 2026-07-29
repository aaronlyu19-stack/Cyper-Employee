package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import cn.caijiajia.channelcore.difference.skzx.crypt.config.EncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.config.SymmetricEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.exception.SkzxBizException;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * 加密解密工具类,提供 DES对称加密/解密  RSA非对称加密/解密
 *
 * @author wangtaotao
 */
public class CipherUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(CipherUtil.class);
    private static final String DEFAULT_ENCODE = "UTF-8";
    /**
     * RSA最大加密明文大小
     */
    private static final int MAX_ENCRYPT_BLOCK = 234;

    /**
     * RSA最大解密密文大小
     */
    private static final int MAX_DECRYPT_BLOCK = 256;

    public static byte[] encrypt(EncryptConfig config, byte[] data) throws SkzxBizException {
        // 校验入参
        validate(data);
        try {
            if (config instanceof RsaEncryptConfig) {
                Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                // 产生加密密钥key
                Key encryptKey = ((RsaEncryptConfig) config).getCompiledPartnerPublicKey();
                // 初始化cipher
                cipher.init(Cipher.ENCRYPT_MODE, encryptKey);
                LOGGER.debug("加密，identifier={}, algorithm={}, provider={}", config.getIdentifier(), cipher.getAlgorithm(), cipher.getProvider().getName());
                return decryptOrEncryptByBlock(data, cipher, MAX_ENCRYPT_BLOCK);
            } else {
                Cipher cipher = Cipher.getInstance(config.getAlgorithm() + "/ECB/PKCS5Padding");
                // 产生加密密钥key
                SecretKey secretKey = (SecretKey) ((SymmetricEncryptConfig) config).getCompiledKey();
                SecureRandom random = new SecureRandom();
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, random);
                LOGGER.debug("加密，identifier={}, algorithm={}, provider={}", config.getIdentifier(), cipher.getAlgorithm(), cipher.getProvider().getName());
                return cipher.doFinal(data);
            }
        } catch (Exception e) {
            throw new SkzxBizException("数据加密异常, 请检查密钥对配置, 配置标识: " + config.getIdentifier() + ", data: " + new String(data), e);
        }
    }

    public static byte[] encrypt(EncryptConfig config, String data) throws SkzxBizException {
        return encrypt(config, data, DEFAULT_ENCODE);
    }

    public static byte[] encrypt(EncryptConfig config, String data, String encode) throws SkzxBizException {
        byte[] bytes;
        try {
            bytes = data.getBytes(encode);
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + encode, e);
        }
        return encrypt(config, bytes);

    }

    public static String encryptToBase64Str(EncryptConfig config, byte[] data) throws SkzxBizException {
        return Base64.encodeBase64String(encrypt(config, data));
    }

    public static String encryptToBase64Str(EncryptConfig config, String data, String encode) throws SkzxBizException {
        return Base64.encodeBase64String(encrypt(config, data, encode));
    }

    public static String encryptToBase64Str(EncryptConfig config, String data) throws SkzxBizException {
        return Base64.encodeBase64String(encrypt(config, data, DEFAULT_ENCODE));
    }


    public static byte[] decrypt(EncryptConfig config, byte[] data) throws SkzxBizException {
        // 校验入参
        validate(data);
        try {
            if (config instanceof RsaEncryptConfig) {
                Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                Key decryptKey = ((RsaEncryptConfig) config).getCompiledPrivateKey();
                cipher.init(Cipher.DECRYPT_MODE, decryptKey);
                LOGGER.debug("解密，identifier={}, algorithm={}, provider={}", config.getIdentifier(), cipher.getAlgorithm(), cipher.getProvider().getName());
                return decryptOrEncryptByBlock(data, cipher, MAX_DECRYPT_BLOCK);
            } else {
                SecretKey secretKey = (SecretKey) ((SymmetricEncryptConfig) config).getCompiledKey();
                Cipher cipher = Cipher.getInstance(config.getAlgorithm() + "/ECB/PKCS5Padding");
                SecureRandom random = new SecureRandom();
                cipher.init(Cipher.DECRYPT_MODE, secretKey, random);
                LOGGER.debug("解密，identifier={}, algorithm={}, provider={}", config.getIdentifier(), cipher.getAlgorithm(), cipher.getProvider().getName());
                return cipher.doFinal(data);
            }
        } catch (Exception e) {
            throw new SkzxBizException("数据解密异常, 请检查密钥对配置, 配置标识: " + config.getIdentifier() + ", data: " + new String(data), e);
        }
    }

    public static byte[] decryptFromBase64Str(EncryptConfig config, String data) throws SkzxBizException {
        return decrypt(config, Base64.decodeBase64(data));
    }

    public static String decryptFromBase64StrToStr(EncryptConfig config, String data) throws SkzxBizException {
        return decryptToStr(config, Base64.decodeBase64(data));
    }

    public static String decryptToStr(EncryptConfig config, byte[] data, String encode) throws SkzxBizException {
        try {
            return new String(decrypt(config, data), encode);
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + Arrays.toString(data) + ", encode: " + encode, e);
        }
    }

    public static String decryptToStr(EncryptConfig config, byte[] data) throws SkzxBizException {
        return decryptToStr(config, data, DEFAULT_ENCODE);
    }

    private static byte[] decryptOrEncryptByBlock(byte[] data, Cipher cipher, int maxBlockSize) throws IllegalBlockSizeException, BadPaddingException, IOException {
        int len = data.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offset = 0;
        byte[] cache;
        int i = 0;
        byte[] cryptData;
        // 对数据分段加密/解密
        try {
            while (len - offset > 0) {
                if (len - offset > maxBlockSize) {
                    cache = cipher.doFinal(data, offset, maxBlockSize);
                } else {
                    cache = cipher.doFinal(data, offset, len - offset);
                }
                out.write(cache, 0, cache.length);
                offset = ++i * maxBlockSize;
            }
            cryptData = out.toByteArray();
        } finally {
            out.close();
        }
        return cryptData;
    }

    private static void validate(byte[] data) throws SkzxBizException {
        if (data == null || data.length == 0) {
            throw new SkzxBizException("加密/解密内容不能为空!");
        }
    }
}
