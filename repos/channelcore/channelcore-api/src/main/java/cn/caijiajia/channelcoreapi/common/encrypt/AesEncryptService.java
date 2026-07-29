package cn.caijiajia.channelcoreapi.common.encrypt;


import cn.caijiajia.channelcoreapi.common.encrypt.bean.AESCoder;
import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptDecryptConfig;
import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptTypeEnum;
import cn.caijiajia.channelcoreapi.common.sign.ISignService;
import cn.caijiajia.channelcoreapi.common.sign.SignTypeEnum;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author wuxiaoxing
 * @date 2023/4/19 15:10
 */
@Slf4j
@Service
public class AesEncryptService implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.AES.name();
    }

    @Override
    public String encrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return JSONUtil.toJsonStr(param);
        }

        JSONObject request = JSON.parseObject(param);
        String encryptParam = (String) JSONPath.read(JSONUtil.toJsonStr(param), encryptDecryptConfig.getEncryptFieldPath());
        JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), encryptToStr(encryptParam, encryptDecryptConfig));

        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.MD5.name());
            String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
            JSONPath.set(request, encryptDecryptConfig.getSignFieldPath(), sign);
        }
        return request.toJSONString();
    }

    /**
     * encryptToStr
     * @param content content
     * @param encryptDecryptConfig encryptDecryptConfig
     * @return String
     */
    public static String encryptToStr(String content, EncryptDecryptConfig encryptDecryptConfig) {
        try {
            byte[] bytes = AESCoder.aesEncryptBytes(content.getBytes(encryptDecryptConfig.getEncoding()), encryptDecryptConfig.getOuterPuk().getBytes(encryptDecryptConfig.getEncoding()), encryptDecryptConfig.getEncryptAlgorithm());
            return Base64.encodeBase64String(bytes);
        } catch (Exception e) {
            log.error("加密失败: " + e);
        }
        return null;
    }


    @Override
    public String decrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.RSA.name());
            signService.verifySign(param, encryptDecryptConfig);
        }

        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }

        String contentString = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        String decryptStr = decryptToStr(contentString, encryptDecryptConfig);
        JSONObject request = JSON.parseObject(param);
        JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), decryptStr);
        return request.toJSONString();
    }

    /**
     * decryptToStr
     * @param contentString contentString
     * @param encryptDecryptConfig encryptDecryptConfig
     * @return String
     */
    public String decryptToStr(String contentString, EncryptDecryptConfig encryptDecryptConfig) {
        try {
            byte[] keyBytes = encryptDecryptConfig.getOuterPuk().getBytes(encryptDecryptConfig.getEncoding());
            byte[] decryptionByte = AESCoder.aesDecryptBytes(Base64.decodeBase64(contentString),
                    keyBytes, encryptDecryptConfig.getEncryptAlgorithm());
            return new String(decryptionByte, encryptDecryptConfig.getEncoding());
        } catch (Exception e) {
            log.info(ResponseEnum.DECRYPT_ERROR.getMsg(), e);
            throw new ApiBizException(ResponseEnum.DECRYPT_ERROR);
        }
    }

}
