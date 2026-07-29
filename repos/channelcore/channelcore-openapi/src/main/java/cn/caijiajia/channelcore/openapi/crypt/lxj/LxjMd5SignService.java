package cn.caijiajia.channelcore.openapi.crypt.lxj;

import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.exception.BizException;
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
@Service
public class LxjMd5SignService implements ISignService {
    @Override
    public String getSignType() {
        return SignTypeEnum.LXJ_MD5.name();
    }

    @Override
    public String sign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {


        Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
        });
        StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
        return sign(stringSubstitutor.replace(encryptDecryptConfig.getSignFields()),
                (String)JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.md5Key"));
    }

    @Override
    public void verifySign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {});
        StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
        if(!verify((String) JSONPath.read(param,encryptDecryptConfig.getSignFieldPath()),
                stringSubstitutor.replace(encryptDecryptConfig.getSignFields()),
                (String)JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.md5Key"))){
            log.info("验签失败:"+param);
            throw new BizException("验签失败, sign: " + JSONPath.read(param,encryptDecryptConfig.getSignFieldPath()));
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
