package cn.caijiajia.channelcoreapi.common.sign;

import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptDecryptConfig;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:56
 */
@Slf4j
@Service("apiMd5SignService")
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
        Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {});
        StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
        if(!verify((String) JSONPath.read(param,encryptDecryptConfig.getSignFieldPath()),
                stringSubstitutor.replace(encryptDecryptConfig.getSignFields()),
                encryptDecryptConfig.getOuterPuk())){
            log.info("验签失败:"+param);
            throw new ApiBizException(ResponseEnum.DECRYPT_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param,encryptDecryptConfig.getSignFieldPath()));
        }

    }
    public boolean verify(String sign, String contentString, String encryptKey){
        String verifySign = sign(contentString, encryptKey);
        return sign.equals(verifySign);
    }

    public String sign(String contentString, String encryptKey){
        contentString = contentString + encryptKey;
        return DigestUtils.md5Hex(contentString);
    }


}
