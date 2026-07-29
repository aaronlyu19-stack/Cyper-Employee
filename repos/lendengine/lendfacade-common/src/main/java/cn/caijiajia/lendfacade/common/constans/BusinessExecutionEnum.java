package cn.caijiajia.lendfacade.common.constans;

/**
 * 业务执行项
 * @author zengxiaojie
 */
public enum BusinessExecutionEnum {

    PEOPLE_CREDIT("人行弹窗"),
    FACE_RECOGNITION("人脸识别"),
    OPEN_ACCOUNT("二类户开户"),
    DYNAMIC_VERIFICATION_CODE("动码"),
    TRANSACTION_PWD("交易密码")
    ;

    private String desc;

    BusinessExecutionEnum(String desc) {
        this.desc = desc;
    }
}
