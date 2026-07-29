package cn.caijiajia.channelcore.openapi.crypt.xykd;

import cn.caijiajia.channelcore.config.constants.EncryptTypeEnum;
import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfig;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.jolokia.util.Base64Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 15:10
 */
@Slf4j
@Service("xykdMd5RsaAesEncryptService")
public class Md5RsaAesEncryptServiceImpl implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    /**
     * RSA最大加密明文大小
     * 1024位的证书，加密时最大支持117个字节，解密时为128
     * 2048位的证书，加密时最大支持245个字节，解密时为256
     */
    private static final int MAX_ENCRYPT_BLOCK = 117;

    /**
     * RSA最大解密密文大小
     * 1024位的证书，加密时最大支持117个字节，解密时为128
     * 2048位的证书，加密时最大支持245个字节，解密时为256
     */
    private static final int MAX_DECRYPT_BLOCK = 128;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.XYKD_MD5_RSA_AES.name();
    }

    @Override
    public String encrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }
        JSONObject request = JSON.parseObject(param);
        // 生成aes的随机密钥
        byte[] aesKey = randomKey(128);
        String encryptParam = JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath()).toString();
        try {
            // 使用aes加密返回内容
            byte[] contentBytes = encryptParam.getBytes(Charset.forName(encryptDecryptConfig.getEncoding()));
            if (aesKey.length != 16) {
                throw new RuntimeException("AES加密失败, 密钥不是128位");
            }
            Cipher cipher = Cipher.getInstance(encryptDecryptConfig.getEncryptType());
            SecretKeySpec keySpec = new SecretKeySpec(aesKey, encryptDecryptConfig.getEncryptType());
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            byte[] encryptedContentBytes = cipher.doFinal(contentBytes);
            String encryptedContent = Base64Util.encode(encryptedContentBytes);
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), encryptedContent);

            // 使用rsa加密随机密钥
            byte[] keyBytes = encryptByPublicKey(aesKey, encryptDecryptConfig.getOuterPuk());
            String key = Base64Util.encode(keyBytes);
            JSONPath.set(request, encryptDecryptConfig.getEncryptKeyFieldPath(), key);

            // 使用md5生成数据签名
            if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
                ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.XYKD_MD5.name());
                String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
                JSONPath.set(request, encryptDecryptConfig.getSignFieldPath(), sign);
            }

            return request.toJSONString();
        } catch (Exception e) {
            log.error("加密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.ENCRYPT_ERROR);
        }
    }

    @Override
    public String decrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 校验签名
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.XYKD_MD5.name());
            signService.verifySign(param, encryptDecryptConfig);
        }

        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }

        JSONObject request = JSON.parseObject(param);
        String encryptParam = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        String key = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptKeyFieldPath());
        try {
            // 使用rsa解密 对称加密的密钥
            byte[] keyBytes = Base64Util.decode(key);
            byte[] aesKey = decryptByPrivateKey(keyBytes, encryptDecryptConfig.getInnerPrk());
            // 使用aes解密 消息内容
            byte[] contentBytes = Base64Util.decode(encryptParam);
            if (aesKey.length != 16) {
                throw new RuntimeException("AES解密失败, 密钥不是128位");
            }
            Cipher cipher = Cipher.getInstance(encryptDecryptConfig.getEncryptType());
            SecretKey keySpec = new SecretKeySpec(aesKey, encryptDecryptConfig.getEncryptType());
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            String decryptedContent = new String(cipher.doFinal(contentBytes), Charset.forName(encryptDecryptConfig.getEncoding()));
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), JSON.parseObject(decryptedContent));
            return request.toJSONString();
        } catch (Exception e) {
            log.error("解密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.DECRYPT_ERROR);
        }
    }


    /**
     * 获取公钥
     */
    private static PublicKey getPublicKey(String key) throws Exception {
        byte[] keyBytes = Base64Util.decode(key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        return publicKey;
    }

    /**
     * 使用公钥加密数据
     *
     * @param data      明文数据
     * @param publicKey 公钥
     */
    public static byte[] encryptByPublicKey(byte[] data, String publicKey) throws Exception {
        // 获取公钥对象
        PublicKey key = getPublicKey(publicKey);
        // 对数据加密
        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        int inputLen = data.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] cache;
        int i = 0;
        // 对数据分段加密
        while (inputLen - offSet > 0) {
            if (inputLen - offSet > MAX_ENCRYPT_BLOCK) {
                cache = cipher.doFinal(data, offSet, MAX_ENCRYPT_BLOCK);
            } else {
                cache = cipher.doFinal(data, offSet, inputLen - offSet);
            }
            out.write(cache, 0, cache.length);
            i++;
            offSet = i * MAX_ENCRYPT_BLOCK;
        }
        byte[] encryptedData = out.toByteArray();
        out.close();
        return encryptedData;
    }

    /**
     * 生成随机密钥
     *
     * @param keySize 密钥位数
     */
    private static byte[] randomKey(int keySize) {
        if (keySize != 128) {
            throw new RuntimeException("AES密钥长度不合法. keySize:" + keySize);
        }
        KeyGenerator kg = null;
        try {
            kg = KeyGenerator.getInstance("AES");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
        kg.init(keySize, new SecureRandom());
        byte[] key = kg.generateKey().getEncoded();
        return key;
    }


    /**
     * 使用私钥解密数据
     *
     * @param encryptedData 密文数据
     * @param privateKey    私钥
     */
    public static byte[] decryptByPrivateKey(byte[] encryptedData, String privateKey) throws Exception {
        // 获取私钥对象
        PrivateKey key = getPrivateKey(privateKey);

        Cipher cipher = Cipher.getInstance("RSA");
        cipher.init(Cipher.DECRYPT_MODE, key);

        int inputLen = encryptedData.length;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] cache;
        int i = 0;
        // 对数据分段解密
        while (inputLen - offSet > 0) {
            if (inputLen - offSet > MAX_DECRYPT_BLOCK) {
                cache = cipher.doFinal(encryptedData, offSet, MAX_DECRYPT_BLOCK);
            } else {
                cache = cipher.doFinal(encryptedData, offSet, inputLen - offSet);
            }
            out.write(cache, 0, cache.length);
            i++;
            offSet = i * MAX_DECRYPT_BLOCK;
        }
        byte[] decryptedData = out.toByteArray();
        out.close();
        return decryptedData;
    }

    /**
     * 获取私钥
     */
    public static PrivateKey getPrivateKey(String key) throws Exception {
        byte[] keyBytes = Base64Util.decode(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PrivateKey privateKey = keyFactory.generatePrivate(keySpec);
        return privateKey;
    }

}
