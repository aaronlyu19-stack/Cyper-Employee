package cn.caijiajia.channelcoreapi.common.encrypt;

import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptDecryptConfig;
import cn.caijiajia.channelcoreapi.common.encrypt.bean.ParamTypeEnum;
import cn.caijiajia.channelcoreapi.config.SecurityConfig;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;


/**
 * @author wuxiaoxing
 * @date 2023/4/17 17:48
 */
@Service("apiEncryptDecryptService")
public class EncryptDecryptService {
    @Autowired
    private ServiceFetchCommon serviceFetchCommon;
    @Autowired
    protected ChannelConfigService channelConfigService;

    public EncryptDecryptConfig loadEncryptDecryptConfig(String channel, ParamTypeEnum paramType) {
        SecurityConfig securityConfig = channelConfigService.getEncryptConfig(channel);
        Optional<EncryptDecryptConfig> encryptConfig = Optional.ofNullable(securityConfig).map(SecurityConfig::getEncryptConfig);
        Optional<EncryptDecryptConfig> decryptConfig = Optional.ofNullable(securityConfig).map(SecurityConfig::getDecryptConfig);
        ValidateUtil.checkArgument(encryptConfig.isPresent() && decryptConfig.isPresent(), "加密解密配置不存在");
        switch (paramType) {
            case REQUEST:
                return decryptConfig.get();
            case RESPONSE:
                return encryptConfig.get();
            default:
                return null;
        }
    }

    public String decrypt(String requestBody, String channel, ParamTypeEnum paramTypeEnum) {
        EncryptDecryptConfig encryptDecryptConfig = loadEncryptDecryptConfig(channel, paramTypeEnum);
        IEncryptService encryptService = serviceFetchCommon.fetchEncryptService(encryptDecryptConfig.getSignEncryptType());
        return encryptService.decrypt(requestBody, encryptDecryptConfig);
    }

    public String encrypt(String requestBody, String channel, ParamTypeEnum paramTypeEnum) {
        EncryptDecryptConfig encryptDecryptConfig = loadEncryptDecryptConfig(channel, paramTypeEnum);
        IEncryptService encryptService = serviceFetchCommon.fetchEncryptService(encryptDecryptConfig.getSignEncryptType());
        return encryptService.encrypt(requestBody, encryptDecryptConfig);
    }

}
