package cn.caijiajia.channelcore.openapi.crypt.dxm;

import cn.caijiajia.channelcore.config.constants.EncryptTypeEnum;
import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.ServiceFetchCommon;
import cn.caijiajia.channelcore.config.service.encrypt.IEncryptService;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.util.dxm.DxmKeyUtil;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.hutool.crypto.KeyUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import jodd.util.URLDecoder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jolokia.util.Base64Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.Charset;
import java.security.Key;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.util.Objects;

import static cn.caijiajia.channelcore.config.constants.Constants.HTTP_ENCRYPT_TYPE;

/**
 * @author wuxiaoxing
 * @date 2023/4/19 15:10
 */
@Slf4j
@Service
public class DxmRsaAesEncryptServiceImpl implements IEncryptService {

    public static final SecureRandom RANDOM = new SecureRandom();
    @Autowired
    private ServiceFetchCommon serviceFetchCommon;
    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.DXM_RSA_AES.name();
    }

    @Override
    public String encrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return JSONUtil.toJsonStr(param);
        }

        Object timestamp = JSONPath.read(param, "$.data.timestamp");
        if (Objects.isNull(timestamp)) {
            JSONObject jsonObject = JSON.parseObject(param);
            JSONPath.set(jsonObject, "$.data.timestamp", String.valueOf(System.currentTimeMillis()));
            param = JSON.toJSONString(jsonObject);
        }

        Object encryptData = JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());

        JSONObject request = new JSONObject();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(encryptDecryptConfig.getChannel());
        request.put("icode", channelConfig.getChannelBaseConfig().getAppId());
        try {
            // 生成aes的随机密钥
            Object symmetricalKeySize = JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.symmetricalKeySize");
            Key aesKey = KeyUtil.generateKey(encryptDecryptConfig.getEncryptType(), (int) symmetricalKeySize);

            // 使用aes加密返回内容
            String dataStr = Objects.nonNull(encryptData) ? Json.format(encryptData) : null;
            Cipher symCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());

            //aes加密 IV
            int blockSize = symCipher.getBlockSize();
            byte[] bytes = new byte[blockSize];
            RANDOM.nextBytes(bytes);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(bytes);

            symCipher.init(Cipher.ENCRYPT_MODE, aesKey, ivParameterSpec);
            byte[] encryptedContentBytes = symCipher.doFinal(dataStr.getBytes(Charset.forName(encryptDecryptConfig.getEncoding())));
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), Base64Util.encode(encryptedContentBytes));

            PublicKey publicKey = DxmKeyUtil.toPublicKey(encryptDecryptConfig.getEncryptKeyAlgorithm(), Base64Util.decode(encryptDecryptConfig.getOuterPuk()));
            Cipher asymCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            asymCipher.init(Cipher.ENCRYPT_MODE, publicKey);

            //rsa加密key
            byte[] keyBytes = asymCipher.doFinal(Base64Util.encode(aesKey.getEncoded()).getBytes(Charset.forName(encryptDecryptConfig.getEncoding())));
            JSONPath.set(request, encryptDecryptConfig.getEncryptKeyFieldPath(), Base64Util.encode(keyBytes));

            //rsa加密iv
            byte[] saltBytes = asymCipher.doFinal(Base64Util.encode(ivParameterSpec.getIV()).getBytes(encryptDecryptConfig.getEncoding()));
            JSONPath.set(request, "$.salt", Base64Util.encode(saltBytes));

            if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
                ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.DXM_RSA.name());
                String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
                JSONPath.set(request, encryptDecryptConfig.getSignFieldPath(), sign);
            }

            String httpEncryptType = "";
            if (Objects.nonNull(HttpReqContextLocal.get()) && HttpReqContextLocal.getArgs().containsKey(HTTP_ENCRYPT_TYPE)) {
                httpEncryptType = (String) HttpReqContextLocal.getArgs().get(HTTP_ENCRYPT_TYPE);
            }

            if ("CALLBACK".equals(httpEncryptType)) {
                JSONPath.set(request, "$.bizType", JSONPath.read(param, "$.bizType"));
            }
            return request.toJSONString();
        } catch (Exception e) {
            log.error("加密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.ENCRYPT_ERROR);
        }

    }


    @Override
    public String decrypt(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        String encryptParam = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        if (StringUtils.isBlank(encryptParam)) {
            return param;
        }
        String httpEncryptType = "";
        if (HttpReqContextLocal.getArgs().containsKey(HTTP_ENCRYPT_TYPE)) {
            httpEncryptType = (String) HttpReqContextLocal.getArgs().get(HTTP_ENCRYPT_TYPE);
        }
        if (!"CALLBACK".equals(httpEncryptType)) {
            param = URLDecoder.decode(param, encryptDecryptConfig.getEncoding());
            encryptParam = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        }

        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.DXM_RSA.name());
            signService.verifySign(param, encryptDecryptConfig);
        }
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }
        JSONObject request = JSON.parseObject(param);
        String key = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptKeyFieldPath());
        String salt = (String) JSONPath.read(param, "$.salt");

        try {
            PrivateKey privateKey = DxmKeyUtil.toPrivateKey(encryptDecryptConfig.getEncryptKeyAlgorithm(), Base64Util.decode(encryptDecryptConfig.getInnerPrk()));

            Cipher asymCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptKeyAlgorithm());
            asymCipher.init(Cipher.DECRYPT_MODE, privateKey);

            // 解密 key
            String decryptedKey = new String(asymCipher.doFinal(Base64Util.decode(key)), Charset.forName(encryptDecryptConfig.getEncoding()));
            JSONPath.set(request, encryptDecryptConfig.getEncryptKeyFieldPath(), decryptedKey);

            // 解密 iv
            String decryptedSalt = new String(asymCipher.doFinal(Base64Util.decode(salt)), Charset.forName(encryptDecryptConfig.getEncoding()));
            JSONPath.set(request, "$.salt", decryptedSalt);

            // 解密报文
            Key aesKey = KeyUtil.generateKey(encryptDecryptConfig.getEncryptType(), Base64Util.decode(decryptedKey));
            IvParameterSpec ivParameterSpec = new IvParameterSpec(Base64Util.decode(decryptedSalt));
            Cipher symCipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            symCipher.init(Cipher.DECRYPT_MODE, aesKey, ivParameterSpec);
            String decryptedContent = new String(symCipher.doFinal(Base64Util.decode(encryptParam)), Charset.forName(encryptDecryptConfig.getEncoding()));
            JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), JSON.parseObject(decryptedContent));
            return request.toJSONString();
        } catch (Exception e) {
            log.error("解密失败: ", e);
            throw new ServiceException(ChannelBusinessErrorEnum.DECRYPT_ERROR);
        }
    }

}
