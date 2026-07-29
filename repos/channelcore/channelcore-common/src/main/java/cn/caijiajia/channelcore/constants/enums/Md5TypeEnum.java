package cn.caijiajia.channelcore.constants.enums;

public enum Md5TypeEnum {
	/** 手机号MD5 **/
    MD5_TYPE_MOBILE("mobile","手机号"),
    /** 身份证MD5 **/
    MD5_TYPE_CERTIFICATENO("certificateNo","身份证号"),
    /** 手机号+身份证MD5 **/
    MD5_TYPE_MOBILECERTIFICATENO("mobileCertificateNo","手机号+身份证MD5"),
    /** 手机号明文 **/
    EXPLICIT_TYPE_MOBILE("explicit_mobile","手机号明文"),
    /** 身份证号明文 **/
    EXPLICIT_TYPE_CERTIFICATENO("explicit_certificateNo","身份证号明文")
    
    ;

    private String code;
    private String name;

    Md5TypeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }


    public String getName() {
        return name;
    }

}
