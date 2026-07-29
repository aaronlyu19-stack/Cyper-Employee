package cn.caijiajia.channelcore.components.common.encrypt;


import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;

/**
 * 加解密服务
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
public interface IEncryptService {

    /**
     * 获取加密类型
     *
     * @return String
     */
    String getSignEncryptType();

    /**
     * 加密
     *
     * @param param                业务参数
     * @param encryptDecryptConfig 加解密配置
     * @return String
     */
    String encrypt(String param, EncryptDecryptConfig encryptDecryptConfig);

    /**
     * 解密
     *
     * @param param                业务参数
     * @param encryptDecryptConfig 加解密配置
     * @return String
     */
    String decrypt(String param, EncryptDecryptConfig encryptDecryptConfig);

}
