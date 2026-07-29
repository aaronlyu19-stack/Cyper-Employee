package cn.caijiajia.channelcore.components.common.encrypt;

import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.sign.ISignService;
import cn.caijiajia.channelcore.constants.channelfront.EncryptTypeEnum;
import cn.caijiajia.channelcore.constants.channelfront.SignTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


/**
 * aes加解密服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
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
        // Map<String, String> apiRequestMap = JSON.parseObject(encryptParam, new TypeReference<Map<String, String>>() {
        // });
        // String paramsString = convertMap2String(apiRequestMap);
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
     *
     * @param content              content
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
     * convertMap2String
     *
     * @param paramsMap paramsMap
     * @return String
     */
    public static String convertMap2String(Map<String, String> paramsMap) {
        StringBuilder content = new StringBuilder();
        List<String> keys = new ArrayList<>(paramsMap.keySet());
        Collections.sort(keys);
        int index = 0;
        for (int i = 0; i < keys.size(); i++) {
            String key = keys.get(i);
            String value = paramsMap.get(key);
            if (!key.isEmpty() && !value.isEmpty()) {
                content.append(index == 0 ? "" : "&").append(key).append("=").append(value);
                index++;
            }
        }
        return content.toString();
    }

    /**
     * decryptToStr
     *
     * @param contentString        contentString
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
            log.error("解密失败: " + e);
            throw new ServiceException(ChannelBusinessErrorEnum.DECRYPT_ERROR);
        }
    }

    /**
     * convertString2Map
     *
     * @param targetString targetString
     * @return Map<String, String>
     */
    public Map<String, String> convertString2Map(String targetString) {
        Map<String, String> map = new HashMap<>();
        String[] strings = targetString.split("&");
        for (int i = 0; i < strings.length; i++) {
            String[] keyValue = strings[i].split("=");
            map.put(keyValue[0], keyValue[1]);
        }
        return map;
    }
}
