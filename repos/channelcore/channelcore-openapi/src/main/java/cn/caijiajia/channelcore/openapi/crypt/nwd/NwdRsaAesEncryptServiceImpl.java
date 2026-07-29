package cn.caijiajia.channelcore.openapi.crypt.nwd;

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
import org.jolokia.util.Base64Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;


/**
 * 你我贷RAS签名+AES加解密
 *
 */
@Slf4j
@Service("nwdRsaAesEncryptServiceImpl")
public class NwdRsaAesEncryptServiceImpl implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.NWD_RSA_AES.name();
    }

    /**
     * 加密方法
     *
     * @param param 待加密的字符串参数
     * @param encryptDecryptConfig 加密/解密配置对象，包含加密配置信息
     * @return 加密后的字符串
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
            JSONObject jsonObject = JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath(),JSONObject.class);
            String content = JSONObject.toJSONString(jsonObject);

            // 生成AES密钥
            String aesKey = RandomStringUtils.randomAlphanumeric((Integer) JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.randomAlphanumeric"));
            // 创建AES密码器，并初始化为加密模式
            Cipher aesCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            SecretKeySpec keySpec = new SecretKeySpec(aesKey.getBytes(encryptDecryptConfig.getEncoding()), encryptDecryptConfig.getEncryptType());
            IvParameterSpec ivSpec = new IvParameterSpec(this.initIV(encryptDecryptConfig.getEncryptAlgorithm()));
            // 初始化
            aesCipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            // 创建AES密码器，并初始化为加密模式
            byte[] encryptByteData = aesCipher.doFinal(content.getBytes(encryptDecryptConfig.getEncoding()));
            String encryptData = Base64Util.encode(encryptByteData);
            // 将加密后的内容设置回原JSON对象指定的字段
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), encryptData);

            // 加密AES密钥，使用从配置中获取的公钥
            X509EncodedKeySpec x509KeySpec =
                    new X509EncodedKeySpec(Base64Util.decode(encryptDecryptConfig.getOuterPuk()));
            KeyFactory keyFactory = KeyFactory.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            Key pubKey = keyFactory.generatePublic(x509KeySpec);
            Cipher rsaCipher = Cipher.getInstance(keyFactory.getAlgorithm());
            rsaCipher.init(Cipher.ENCRYPT_MODE, pubKey);
            //加密密钥
            String encryptAesKey = Base64Util.encode(rsaCipher.doFinal((aesKey.getBytes())));
            // 将加密后的AES密钥设置回原JSON对象指定的字段
            JSONPath.set(request, encryptDecryptConfig.getEncryptKeyFieldPath(), encryptAesKey);
            // 如果配置了签名，则进行签名操作
            if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
                ISignService signService = serviceFetchCommon.fetchSignService(encryptDecryptConfig.getSignType());
                String sign = signService.sign(JSONObject.toJSONString(encryptData), encryptDecryptConfig);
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

    /**
     * 解密函数
     *
     * @param param 待解密的参数，预期为JSON字符串
     * @param encryptDecryptConfig 加解密配置，包含公钥、私钥等信息
     * @return 解密后的字符串
     */
    @Override
    public String decrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        // 验证签名
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.RSA.name());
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
            Key priKey = keyFactory.generatePrivate(pkcs8KeySpec);
            // 使用AES密钥解密加密参数
            Cipher rsaCipher = Cipher.getInstance(keyFactory.getAlgorithm());
            rsaCipher.init(Cipher.DECRYPT_MODE, priKey);
            String key = new String(rsaCipher.doFinal(Base64Util.decode(aesKey)),encryptDecryptConfig.getEncoding());

            // 将解密内容设置回JSON对象
            Cipher aesCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(encryptDecryptConfig.getEncoding()), encryptDecryptConfig.getEncryptType());
            IvParameterSpec ivSpec = new IvParameterSpec(this.initIV(encryptDecryptConfig.getEncryptAlgorithm()));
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


    /**
     * 初始化向
     *
     * @param aesCbcPkcAlg
     * @return
     */
    private byte[] initIV(String aesCbcPkcAlg) {
        Cipher cp;
        try {
            cp = Cipher.getInstance(aesCbcPkcAlg);
            int blockSize = cp.getBlockSize();
            byte[] iv = new byte[blockSize];
            for (int i = 0; i < blockSize; ++i) {
                iv[i] = 0;
            }
            return iv;
        } catch (Exception e) {
            int blockSize = 16;
            byte[] iv = new byte[blockSize];
            for (int i = 0; i < blockSize; ++i) {
                iv[i] = 0;
            }
            return iv;
        }
    }

}
