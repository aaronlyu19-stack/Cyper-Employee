package cn.caijiajia.channelcore.components.common;

import cn.caijiajia.channelcore.components.common.encrypt.IEncryptService;
import cn.caijiajia.channelcore.constants.channelfront.ParamTypeEnum;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import cn.caijiajia.channelcore.repository.settlerule.EncryptDecryptConfigRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 加解密服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Service
public class EncryptDecryptService {
    @Autowired
    private ServiceFetchCommon serviceFetchCommon;
    @Autowired
    private EncryptDecryptConfigRepo encryptDecryptConfigRepo;

    /**
     * 加载加密配置
     *
     * @param channel   渠道
     * @param paramType 参数类型
     * @return EncryptDecryptConfig
     */
    public EncryptDecryptConfig loadEncryptDecryptConfig(String channel, String paramType) {
        return refreshEncryptDecryptConfig(channel, paramType);
    }

    /**
     * 解密
     *
     * @param requestBody   请求体
     * @param channel       渠道
     * @param paramTypeEnum 参数类型
     * @return String
     */
    public String decrypt(String requestBody, String channel, ParamTypeEnum paramTypeEnum) {
        EncryptDecryptConfig encryptDecryptConfig = loadEncryptDecryptConfig(channel, paramTypeEnum.name());
        IEncryptService encryptService = serviceFetchCommon.fetchEncryptService(encryptDecryptConfig.getSignEncryptType());
        return encryptService.decrypt(requestBody, encryptDecryptConfig);
    }

    /**
     * 加密
     *
     * @param requestBody   请求体
     * @param channel       渠道
     * @param paramTypeEnum 参数类型
     * @return String
     */
    public String encrypt(String requestBody, String channel, ParamTypeEnum paramTypeEnum) {
        EncryptDecryptConfig encryptDecryptConfig = loadEncryptDecryptConfig(channel, paramTypeEnum.name());
        IEncryptService encryptService = serviceFetchCommon.fetchEncryptService(encryptDecryptConfig.getSignEncryptType());
        return encryptService.encrypt(requestBody, encryptDecryptConfig);
    }

    /**
     * 刷新加密配置
     *
     * @param channel   渠道
     * @param paramType 参数类型
     * @return EncryptDecryptConfig
     */
    public synchronized EncryptDecryptConfig refreshEncryptDecryptConfig(String channel, String paramType) {
        String key = channel + "_" + paramType;
        EncryptDecryptConfig EncryptDecryptConfig = encryptDecryptConfigRepo.queryByChannelAndType(channel, paramType);
        return EncryptDecryptConfig;
    }
}
