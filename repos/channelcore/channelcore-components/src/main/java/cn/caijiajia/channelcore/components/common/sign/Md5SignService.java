package cn.caijiajia.channelcore.components.common.sign;

import cn.caijiajia.channelcore.constants.channelfront.SignTypeEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * MD5签名服务
 *
 * @author wuxiaoxing
 * @date 2023/4/18 15:56
 */
@Slf4j
@Service
public class Md5SignService implements ISignService {
    @Override
    public String getSignType() {
        return SignTypeEnum.MD5.name();
    }

    @Override
    public String sign(String param, EncryptDecryptConfig encryptDecryptConfig) {
        Map<String, String> requestMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
        });
        StringSubstitutor stringSubstitutor = new StringSubstitutor(requestMap);
        return sign(stringSubstitutor.replace(encryptDecryptConfig.getSignFields()),
                encryptDecryptConfig.getOuterPuk());
    }

    @Override
    public void verifySign(String param, EncryptDecryptConfig encryptDecryptConfig) {
        Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
        });
        StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
        if (!verify((String) JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()),
                stringSubstitutor.replace(encryptDecryptConfig.getSignFields()),
                encryptDecryptConfig.getOuterPuk())) {
            log.info("验签失败:" + param);
            throw new BizException("验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
        }

    }

    /**
     * 验签
     *
     * @param sign          签名
     * @param contentString 请求参数字符串
     * @param encryptKey    加密key
     * @return boolean
     */
    public boolean verify(String sign, String contentString, String encryptKey) {
        String verifySign = sign(contentString, encryptKey);
        return sign.equals(verifySign);
    }

    /**
     * 签名
     *
     * @param contentString 签名所需的参数字符串
     * @param encryptKey    加密key
     * @return String
     */
    public String sign(String contentString, String encryptKey) {
        contentString = contentString + encryptKey;
        return DigestUtils.md5Hex(contentString);
    }


}
