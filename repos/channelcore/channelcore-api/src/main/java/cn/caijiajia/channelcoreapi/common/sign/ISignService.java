package cn.caijiajia.channelcoreapi.common.sign;


import cn.caijiajia.channelcoreapi.common.encrypt.bean.EncryptDecryptConfig;

/**
 * @author wuxiaoxing
 * @date 2023/4/18 15:52
 */
public interface ISignService {
    String getSignType();

    String sign(String param, EncryptDecryptConfig encryptDecryptConfig);

    void verifySign(String param,EncryptDecryptConfig encryptDecryptConfig);
}
