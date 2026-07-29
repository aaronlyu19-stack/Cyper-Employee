package cn.caijiajia.channelcore.constants.channelfront;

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
    /**
     * RSA签名无加解密
     */
    RSA_SIGN_NOT_CRYPT,
    XYKD_MD5_RSA_AES,
    DXM_RSA_AES,
    MSXJ_SM2_SM4,
    HTJR_RSA_AES,
    ;

}
