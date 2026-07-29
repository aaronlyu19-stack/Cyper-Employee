package cn.caijiajia.hbloandeal.aspect;

/**
 *  协议参数类型
 */
public enum AgreementParamType {

    STATIC("静态协议"),FORCE("强制阅读协议");

    AgreementParamType(String caption){
        this.caption = caption;
    }

    private String caption;
}
