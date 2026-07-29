package cn.caijiajia.channelcoreapi.common.encrypt;


import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptDecryptConfig;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:16
 */
public interface IEncryptService {

    String getSignEncryptType();

    String encrypt(String param, EncryptDecryptConfig encryptDecryptConfig);

    String decrypt(String param, EncryptDecryptConfig encryptDecryptConfig);

}
