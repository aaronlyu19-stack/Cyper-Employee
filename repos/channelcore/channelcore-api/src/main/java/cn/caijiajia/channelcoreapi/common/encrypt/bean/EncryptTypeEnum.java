package cn.caijiajia.channelcoreapi.common.encrypt.bean;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 加解密类型
 * @author wuxiaoxing
 * @date 2023/4/19 16:56
 */
@Getter
@AllArgsConstructor
public enum EncryptTypeEnum {
    DES,
    AES,
    RSA,
    RSA_AES,
    RSA_DES,
    MD5_AES,
    MD5_DES,
    ;

}
