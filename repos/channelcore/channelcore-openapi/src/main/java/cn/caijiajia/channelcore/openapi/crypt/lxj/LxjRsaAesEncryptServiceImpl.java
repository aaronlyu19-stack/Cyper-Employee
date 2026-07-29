package cn.caijiajia.channelcore.openapi.crypt.lxj;

import cn.caijiajia.channelcore.config.constants.EncryptTypeEnum;
import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jolokia.util.Base64Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Objects;

/**
 * LXJ 加解密
 * @author xiayu
 */
@Slf4j
@Service
public class LxjRsaAesEncryptServiceImpl implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    private static final String SIGNATURE_PADDING = "RSA/ECB/PKCS1Padding";

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.LXJ_RSA_AES.name();
    }

    /**
     * 根据配置对参数进行加密。
     * 如果配置指示不需要加密，则直接返回参数的JSON字符串形式。
     * 如果需要加密，则使用AES算法加密指定字段，并使用RSA算法加密AES密钥。
     * 如果配置了签名，则对加密后的数据进行签名。
     *
     * @param param 待加密的参数。
     * @param encryptDecryptConfig 加密/解密配置，包含加密算法、密钥、加密字段路径等信息。
     * @return 加密后的JSON字符串。
     * @throws ServiceException 如果加密过程中发生错误。
     */
    @Override
    public String encrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 判断是否需要加密，如果不需要，则直接返回原参数的JSON字符串形式
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return JSONUtil.toJsonStr(param);
        }
        try {
            // 解析输入的参数为JSONObject
            JSONObject request = JSON.parseObject(param);
            // 获取需要加密的内容
            String content = JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath()).toString();
            // 生成AES密钥
            String aesKey = RandomStringUtils.randomAlphanumeric((Integer) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.randomAlphanumeric"));
            byte[] secretKeyBytes = aesKey.getBytes(encryptDecryptConfig.getEncoding());
            byte[] ivBytes = Arrays.copyOfRange(secretKeyBytes, 0, 16);
            // 创建AES密码器，并初始化为加密模式
            SecretKeySpec keySpec = new SecretKeySpec(secretKeyBytes, encryptDecryptConfig.getEncryptType());
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            Cipher aesCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            aesCipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] srcBytes = getBytes(encryptDecryptConfig, content, aesCipher.getBlockSize());
            // 创建AES密码器，并初始化为加密模式
            byte[] encryptByteData = aesCipher.doFinal(srcBytes);
            String encryptData = Base64Util.encode(encryptByteData);
            // 将加密后的内容设置回原JSON对象指定的字段
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), encryptData);

            // 加密AES密钥，使用从配置中获取的公钥
            X509EncodedKeySpec x509KeySpec =
                    new X509EncodedKeySpec(Base64Util.decode(encryptDecryptConfig.getOuterPuk()));
            KeyFactory keyFactory = KeyFactory.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            RSAPublicKey pubKey = (RSAPublicKey)keyFactory.generatePublic(x509KeySpec);
            Cipher rsaCipher = Cipher.getInstance(keyFactory.getAlgorithm());
            rsaCipher.init(Cipher.ENCRYPT_MODE, pubKey);
            //加密密钥
            byte[] originalSignPublicKeyEncrypt = rsaSplitCodec(rsaCipher,Cipher.ENCRYPT_MODE,aesKey.getBytes(),pubKey.getModulus().bitLength());
            String encryptAesKey = Base64Util.encode(originalSignPublicKeyEncrypt);
            // 将加密后的AES密钥设置回原JSON对象指定的字段
            JSONPath.set(request, encryptDecryptConfig.getEncryptKeyFieldPath(), encryptAesKey);
            // 如果配置了签名，则进行签名操作
            if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
                ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.LXJ_MD5.name());
                String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
                // 将签名结果设置回原JSON对象指定的字段
                JSONPath.set(request, encryptDecryptConfig.getSignFieldPath(), sign);
            }
            // 返回加密并可能已签名的JSON对象字符串
            return request.toJSONString();
        } catch (Exception e) {
            log.error("加密失败: " + e);
            throw new ServiceException(ChannelBusinessErrorEnum.ENCRYPT_ERROR);
        }
    }

    private static byte[] getBytes(EncryptDecryptConfigWithBLOBs encryptDecryptConfig, String content, int blockSize) throws UnsupportedEncodingException {
        byte[] input = content.getBytes(encryptDecryptConfig.getEncoding());
        int inputLength = input.length;
        int srcLength;
        byte[] srcBytes;
        if (0 != inputLength % blockSize) {
            srcLength = inputLength + (blockSize - inputLength % blockSize);
            srcBytes = new byte[srcLength];
            System.arraycopy(input, 0, srcBytes, 0, inputLength);
        } else {
            srcBytes = input;
        }
        return srcBytes;
    }


    /**
     * 解密方法。
     * 根据配置，对输入的参数进行签名验证和解密操作。
     * 如果配置了签名验证，则先进行签名验证。
     * 如果配置了加密，则使用RSA解密AES密钥，并使用AES密钥解密加密参数。
     *
     * @param param 待解密的参数，预期是经过加密和签名处理的JSON字符串。
     * @param encryptDecryptConfig 加密解密配置，包含签名、加密相关的信息和算法配置。
     * @return 解密后的参数字符串。
     * @throws ServiceException 如果解密过程中出现错误，抛出此异常。
     */
    public String decrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 验证签名
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.LXJ_MD5.name());
            signService.verifySign(param, encryptDecryptConfig);
        }

        // 如果配置为不加密，则直接返回原始参数
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }

        // 解析JSON参数
        JSONObject request = JSON.parseObject(param);
        // 获取AES密钥和加密参数
        String aesKey = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptKeyFieldPath());
        String encryptParam = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        try {
            // 使用私钥解密AES密钥
            PKCS8EncodedKeySpec pkcs8KeySpec =
                    new PKCS8EncodedKeySpec(Base64Util.decode(encryptDecryptConfig.getInnerPrk()));
            KeyFactory keyFactory = KeyFactory.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            RSAPrivateKey priKey = (RSAPrivateKey) keyFactory.generatePrivate(pkcs8KeySpec);
            // 使用AES密钥解密加密参数
            Cipher rsaCipher = Cipher.getInstance(SIGNATURE_PADDING);
            rsaCipher.init(Cipher.DECRYPT_MODE, priKey);
            byte[] plainBytes = rsaSplitCodec(rsaCipher, Cipher.DECRYPT_MODE, Base64Util.decode(aesKey), priKey.getModulus().bitLength());
            String key = new String(plainBytes,encryptDecryptConfig.getEncoding());
            byte[] secretKeyBytes = key.getBytes(encryptDecryptConfig.getEncoding());
            byte[] ivBytes = Arrays.copyOfRange(secretKeyBytes, 0, 16);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            SecretKey keySpec = new SecretKeySpec(secretKeyBytes, encryptDecryptConfig.getEncryptType());
            Cipher aesCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            aesCipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            String decryptedContent = new String(aesCipher.doFinal(Base64Util.decode(encryptParam)), Charset.forName(encryptDecryptConfig.getEncoding()));
            // 将解密内容设置回JSON对象
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), JSON.parseObject(decryptedContent));
            return request.toJSONString();
        }catch (Exception e){
            log.error("解密失败: " + e);
            throw new ServiceException(ChannelBusinessErrorEnum.DECRYPT_ERROR);
        }
    }


    /***
     * 16进制字符串转换为byte数组,输入字符串要大写
     *
     * @param hexString
     * @return
     */
    private static byte[] hexStringToBytes(String hexString) {
        if (hexString == null || hexString.equals("")) {
            return null;
        }
        hexString = hexString.toUpperCase();
        int length = hexString.length() / 2;
        char[] hexChars = hexString.toCharArray();
        byte[] d = new byte[length];
        for (int i = 0; i < length; i++) {
            int pos = i * 2;
            d[i] = (byte) (charToByte(hexChars[pos]) << 4 | charToByte(hexChars[pos + 1]) & 0xff);
        }
        return d;
    }

    private static int resetKeySize(int keySize) {
        if (keySize <= 1024) {
            return 1024;
        } else if (keySize <= 2048) {
            return 2048;
        } else if (keySize <= 4096) {
            return 4096;
        } else {
            throw new RuntimeException("未知的私钥长度");
        }
    }

    //rsa切割解码  , ENCRYPT_MODE,加密数据   ,DECRYPT_MODE,解密数据
    private static byte[] rsaSplitCodec(Cipher cipher, int opmode, byte[] datas, int keySize) {
        int maxBlock = 0;  //最大块
        if (opmode == Cipher.DECRYPT_MODE) {
            maxBlock = resetKeySize(keySize) / 8;
        } else {
            maxBlock = resetKeySize(keySize) / 8 - 11;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offSet = 0;
        byte[] buff;
        int i = 0;
        try {
            while (datas.length > offSet) {
                if (datas.length - offSet > maxBlock) {
                    //可以调用以下的doFinal（）方法完成加密或解密数据：
                    buff = cipher.doFinal(datas, offSet, maxBlock);
                } else {
                    buff = cipher.doFinal(datas, offSet, datas.length - offSet);
                }
                out.write(buff, 0, buff.length);
                i++;
                offSet = i * maxBlock;
            }
            byte[] resultDatas = out.toByteArray();
            //IOUtils.closeQuietly(out);
            return resultDatas;
        } catch (Exception e) {
            throw new RuntimeException("加解密阀值为[" + maxBlock + "]的数据时发生异常", e);
        } finally {
            if (out != null) {
                try {
                    out.close();
                } catch (Exception e) {
                    log.warn("关闭流异常", e);
                }
            }
        }

    }

    private static byte charToByte(char c) {
        return (byte) "0123456789ABCDEF".indexOf(c);
    }

}
