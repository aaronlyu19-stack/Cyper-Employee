package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import cn.caijiajia.channelcore.difference.skzx.crypt.config.RsaEncryptConfig;
import cn.caijiajia.channelcore.difference.skzx.crypt.exception.SkzxBizException;
import org.apache.commons.codec.binary.Base64;

import java.io.UnsupportedEncodingException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;

/**
 * 提供签名及验签方法
 *
 * @author wangtaotao
 */
public class SignUtil {
    private static final String DEFAULT_ENCODE = "UTF-8";

    private static final String SIGN_ALGO = "SHA256WithRSA";

    public static byte[] sign(RsaEncryptConfig config, byte[] data) throws SkzxBizException {
        // 校验入参
        validate(data);
        try {
            Signature signature = Signature.getInstance(SIGN_ALGO);
            RSAPrivateKey decryptKey = (RSAPrivateKey) config.getCompiledPrivateKey();
            signature.initSign(decryptKey);
            signature.update(data);
            return signature.sign();
        } catch (Exception e) {
            throw new SkzxBizException("数据签名异常, 请检查密钥对配置, 配置标识: " + config.getIdentifier(), e);
        }
    }

    public static String signToBase64Str(RsaEncryptConfig config, byte[] data) throws SkzxBizException {
        return Base64.encodeBase64String(sign(config, data));
    }

    public static byte[] sign(RsaEncryptConfig config, String data, String encode) throws SkzxBizException {
        try {
            return sign(config, data.getBytes(encode));
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + encode, e);
        }
    }

    public static String signToBase64Str(RsaEncryptConfig config, String data, String encode) throws SkzxBizException {
        try {
            return signToBase64Str(config, data.getBytes(encode));
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + encode, e);
        }
    }

    public static String signToBase64Str(RsaEncryptConfig config, String data) throws SkzxBizException {
        try {
            return signToBase64Str(config, data.getBytes(DEFAULT_ENCODE));
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + DEFAULT_ENCODE, e);
        }
    }

    public static byte[] sign(RsaEncryptConfig config, String data) throws SkzxBizException {
        return sign(config, data, DEFAULT_ENCODE);
    }

    public static boolean checkSign(RsaEncryptConfig config, byte[] data, byte[] sign) throws SkzxBizException {
        // 校验入参
        validate(data);
        try {
            Signature signature = Signature.getInstance(SIGN_ALGO);
            signature.initVerify((PublicKey) config.getCompiledPartnerPublicKey());
            signature.update(data);
            return signature.verify(sign);
        } catch (Exception e) {
            throw new SkzxBizException("数据验签异常, 请检查密钥对配置, 配置标识 : " + config.getIdentifier() + ", sign: " + new String(sign), e);
        }
    }

    public static boolean checkSign(RsaEncryptConfig config, String data, String encode, byte[] sign) throws SkzxBizException {
        try {
            return checkSign(config, data.getBytes(encode), sign);
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + encode, e);
        }
    }

    public static boolean checkSign(RsaEncryptConfig config, String data, byte[] sign) throws SkzxBizException {
        try {
            return checkSign(config, data.getBytes(DEFAULT_ENCODE), sign);
        } catch (UnsupportedEncodingException e) {
            throw new SkzxBizException("数据转换成字节数组异常, 请检查编码, data: " + data + ", encode: " + DEFAULT_ENCODE, e);
        }
    }

    public static boolean checkSignFromBase64Str(RsaEncryptConfig config, byte[] data, String sign) throws SkzxBizException {
        return checkSign(config, data, Base64.decodeBase64(sign));
    }

    public static boolean checkSignFromBase64Str(RsaEncryptConfig config, String data, String sign) throws SkzxBizException {
        return checkSign(config, data, Base64.decodeBase64(sign));
    }

    public static boolean checkSignFromBase64Str(RsaEncryptConfig config, String data, String encode, String sign) throws SkzxBizException {
        return checkSign(config, data, encode, Base64.decodeBase64(sign));
    }

    private static void validate(byte[] data) throws SkzxBizException {
        if (data == null || data.length == 0) {
            throw new SkzxBizException("加密内容不能为空!");
        }
    }
}
