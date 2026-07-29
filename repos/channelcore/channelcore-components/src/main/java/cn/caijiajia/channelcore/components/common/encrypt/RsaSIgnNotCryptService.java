package cn.caijiajia.channelcore.components.common.encrypt;

import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.sign.ISignService;
import cn.caijiajia.channelcore.constants.channelfront.EncryptTypeEnum;
import cn.caijiajia.channelcore.constants.channelfront.SignTypeEnum;
import cn.caijiajia.channelcore.repository.entity.EncryptDecryptConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * rsa 无签名 加解密
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
@Service
public class RsaSIgnNotCryptService implements IEncryptService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    @Override
    public String getSignEncryptType() {
        return EncryptTypeEnum.RSA_SIGN_NOT_CRYPT.name();
    }

    @Override
    public String encrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        return param;
    }

    @Override
    public String decrypt(String param, EncryptDecryptConfig encryptDecryptConfig) {
        if (BooleanUtils.isTrue(encryptDecryptConfig.getSign())) {
            ISignService signService = serviceFetchCommon.fetchSignService(SignTypeEnum.RSA.name());
            signService.verifySign(param, encryptDecryptConfig);
        }
        return param;
    }

}
