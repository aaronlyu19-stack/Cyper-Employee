package cn.caijiajia.channelcoreapi.constants.access;

/**
 * @author 黄士民
 * @date 2025/1/6 14:15
 */
public enum AccessFactor {

    /**
     * 手机号MD5
     **/
    MOBILE_MD5,

    /**
     * 身份证MD5
     **/
    CERTIFICATE_NO_MD5,

    /**
     * 手机号MD5 + 身份证MD5
     **/
    MOBILE_MD5_AND_CERTIFICATE_NO_MD5,

    /**
     * 手机号+身份证MD5
     **/
    MOBILE_CERTIFICATE_NO_MD5,

    /**
     * 姓名+身份证MD5
     */
    NAME_CERTIFICATE_NO_MD5,

    /**
     * 手机号明文
     **/
    MOBILE,

    /**
     * 身份证号明文
     **/
    CERTIFICATE_NO;

}
