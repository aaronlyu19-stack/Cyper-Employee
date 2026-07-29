package cn.caijiajia.channelcore.components.common.encrypt;

import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.sign.ISignService;
import cn.caijiajia.channelcore.constants.channelfront.EncryptTypeEnum;
import cn.caijiajia.channelcore.constants.channelfront.SignTypeEnum;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.security.SecureRandom;
import java.util.*;

import static cn.caijiajia.channelcore.constants.channelfront.Constants.BIZ_REQUEST_METHOD;


/**
 * md5 + aes 加密
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
@Service
public class Md5AesEncryptService implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.MD5_AES.name();
    }

    @Override
    public String encrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return JSONUtil.toJsonStr(param);
        }

        JSONObject request = JSON.parseObject(param);
        String encryptParam = (String) JSONPath.read(JSONUtil.toJsonStr(param), encryptDecryptConfig.getEncryptFieldPath());
        Map<String, String> apiRequestMap = JSON.parseObject(encryptParam, new TypeReference<Map<String, String>>() {
        });
        String paramsString = convertMap2String(apiRequestMap);
        JSONPath.set(request,encryptDecryptConfig.getEncryptFieldPath(),encryptToStr(paramsString,encryptDecryptConfig));

        if(BooleanUtils.isTrue(encryptDecryptConfig.getSign())){
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.MD5.name());
            String sign = signService.sign(request.toJSONString(), encryptDecryptConfig);
            JSONPath.set(request,encryptDecryptConfig.getSignFieldPath(),sign);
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
            // 生成密钥
            KeyGenerator keyGen = KeyGenerator.getInstance(encryptDecryptConfig.getEncryptType());
            SecureRandom secureRandom = SecureRandom.getInstance(encryptDecryptConfig.getSecureRandomAlgorithm());
            secureRandom.setSeed(encryptDecryptConfig.getOuterPuk().getBytes());
            keyGen.init(128, secureRandom);
            SecretKey secretKey = keyGen.generateKey();
            // 创建密码器
            Cipher cipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            byte[] byteContent = content.getBytes(Charset.forName(encryptDecryptConfig.getEncoding()));
            // 初始化
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            // 加密
            byte[] encryptByteData = cipher.doFinal(byteContent);

            Base64.Encoder encoder = Base64.getEncoder();
            String result = encoder.encodeToString(encryptByteData);
            // 去掉签名中的换行符
            result = result.replaceAll("\r\n", "").replaceAll("\n", "");
            return result;
        } catch (Exception e) {
            log.error("加密失败: " + e);
        }
        return null;
    }


    @Override
    public String decrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.MD5.name());
            signService.verifySign(param, encryptDecryptConfig);
        }

        if (BooleanUtils.isNotTrue(encryptDecryptConfig.getEncrypt())) {
            return param;
        }

        String contentString = (String) JSONPath.read(param, encryptDecryptConfig.getEncryptFieldPath());
        String decryptStr = decryptToStr(contentString, encryptDecryptConfig);
        Map<String, String> apiParamsMap = convertString2Map(decryptStr);
        apiParamsMap.put(BIZ_REQUEST_METHOD, (String) JSONPath.read(param, encryptDecryptConfig.getMethodFieldPath()));
        JSONObject request = JSON.parseObject(param);
        JSONPath.set(request, encryptDecryptConfig.getEncryptFieldPath(), apiParamsMap);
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
            Base64.Decoder decoder = Base64.getDecoder();
            KeyGenerator kgen = KeyGenerator.getInstance(encryptDecryptConfig.getEncryptType());
            SecureRandom random = SecureRandom.getInstance(encryptDecryptConfig.getSecureRandomAlgorithm());
            random.setSeed(encryptDecryptConfig.getOuterPuk().getBytes());
            kgen.init(128, random);
            Cipher cipher = Cipher.getInstance(encryptDecryptConfig.getEncryptAlgorithm());
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(kgen.generateKey().getEncoded(), encryptDecryptConfig.getEncryptType()));
            byte[] decryptBytes = cipher.doFinal(decoder.decode(contentString));
            return new String(decryptBytes);
        } catch (Exception e) {
            log.error("解密失败: " + e);
        }
        return null;
    }

    /**
     * convertString2Map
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

    /**
     * convertMap2String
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
}
