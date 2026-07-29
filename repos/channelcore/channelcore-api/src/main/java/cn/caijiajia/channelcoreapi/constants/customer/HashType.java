package cn.caijiajia.channelcoreapi.constants.customer;

/**
 * 加密标识枚举。
 * @author wangtaotao
 */
public enum HashType {

    /**
     * 手机号对应的加密标识。
     */
    MOBILE_MD5,

    /**
     * 身份证对应的加密标识。
     */
    CERTIFICATE_NO_MD5,

    /**
     * 手机号与身份证组合对应的加密标识。
     */
    MOBILE_CERTIFICATE_NO_MD5,

    /**
     * 身份证与手机号组合对应的加密标识。
     */
    CERTIFICATE_NO_MOBILE_MD5,

    /**
     * 姓名与手机号组合对应的加密标识。
     */
    NAME_MOBILE_MD5,

    /**
     * 姓名与身份证组合对应的加密标识。
     */
    NAME_CERTIFICATE_NO_MD5,

    /**
     * 手机号、身份证与姓名组合对应的加密标识。
     */
    MOBILE_CERTIFICATE_NO_NAME_MD5,

    /**
     * 身份证使用 SHA256 加密的标识。
     */
    CERTIFICATE_NO_SHA256;

}
