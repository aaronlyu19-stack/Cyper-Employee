package cn.caijiajia.channelcore.components.common.sign;


import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;

/**
 * 签名接口
 *
 * @author wuxiaoxing
 * @date 2023/4/18 15:52
 */
public interface ISignService {
    /**
     * 获取签名类型
     *
     * @return String
     */
    String getSignType();

    /**
     * 签名
     *
     * @param param                业务参数
     * @param encryptDecryptConfig 加密解密配置
     * @return String
     */
    String sign(String param, EncryptDecryptConfig encryptDecryptConfig);

    /**
     * 验签
     *
     * @param param                业务参数
     * @param encryptDecryptConfig 加密解密配置
     */
    void verifySign(String param, EncryptDecryptConfig encryptDecryptConfig);
}
