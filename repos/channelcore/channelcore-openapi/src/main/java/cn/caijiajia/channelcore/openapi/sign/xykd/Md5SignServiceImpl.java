package cn.caijiajia.channelcore.openapi.sign.xykd;

import cn.caijiajia.channelcore.config.constants.SignTypeEnum;
import cn.caijiajia.channelcore.config.service.sign.ISignService;
import cn.caijiajia.channelcore.dal.mybatis.model.EncryptDecryptConfigWithBLOBs;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.TypeReference;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.util.Map;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:56
 */
@Slf4j
@Service("xykdMd5SignService")
public class Md5SignServiceImpl implements ISignService {

    @Autowired
    private ConfigsUtil configsUtil;

    @Override
    public String getSignType() {
        return SignTypeEnum.XYKD_MD5.name();
    }

    @Override
    public String sign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
            });
            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(encryptDecryptConfig.getChannel());
            paramsMap.put("referralKey",channelConfig.getChannelBaseConfig().getAppId());
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);
            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields())
                    + JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.md5Key");
            return sign(content, encryptDecryptConfig.getSignEncoding());
        } catch (Exception e) {
            log.info("加签失败:", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_ERROR);
        }

    }

    @Override
    public void verifySign(String param, EncryptDecryptConfigWithBLOBs encryptDecryptConfig) {
        try {
            Map<String, String> paramsMap = JSON.parseObject(param, new TypeReference<Map<String, String>>() {
            });

            ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(encryptDecryptConfig.getChannel());
            paramsMap.put("referralKey",channelConfig.getChannelBaseConfig().getAppId());
            StringSubstitutor stringSubstitutor = new StringSubstitutor(paramsMap);

            String content = stringSubstitutor.replace(encryptDecryptConfig.getSignFields())
                    + JSONPath.read(encryptDecryptConfig.getExtInfo(), "$.md5Key");
            String sign = (String) JSONPath.read(param, encryptDecryptConfig.getSignFieldPath());

            if (!sign.equalsIgnoreCase(sign(content, encryptDecryptConfig.getSignEncoding()))) {
                log.info("验签失败:" + param);
                throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR.getCode(), "验签失败, sign: " + JSONPath.read(param, encryptDecryptConfig.getSignFieldPath()));
            }
        } catch (Exception e) {
            log.info("验签失败:", e);
            throw new ServiceException(ChannelBusinessErrorEnum.SIGN_CHECK_ERROR);
        }
    }

    public String sign(String content, String signEncoding) {
        return Hashing.md5().newHasher()
                .putBytes(content.getBytes(Charset.forName(signEncoding)))
                .hash().toString();
    }


}
