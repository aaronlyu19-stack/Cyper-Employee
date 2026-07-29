package cn.caijiajia.channelcore.difference.skzx.crypt.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wangxiangyu
 */
@Getter
@AllArgsConstructor
public enum EncryptEnum {

    /**
     * RSA 加密算法,公钥使用X509证书标准,私钥使用pkcs8标准
     */
    RSA("RSA", "RSA加密算法"),

    /**
     * DES 加密算法
     */
    DES("DES", "DES加密算法"),

    /**
     * DES 加密算法
     */
    AES("AES", "AES加密算法");

    private final String code;
    private final String desc;

}
