package cn.caijiajia.hbloandeal.common.enums;

/**
 * 埋点类型
 *
 * @author chenxinxin
 */
public enum UserLendBehaviorStepEnum {

    /**
     * 强读协议
     */
    PBC_AGREEMENT("强读协议", "pbcAgreementBuryingHandler"),
    /**
     * 人脸识别
     */
    FACE_IDENTIFY("人脸识别", "faceIdentifyBuryingHandler"),
    /**
     * 外部页面
     */
    OPEN_ACCOUNT("外部页面", "openAccountBuryingHandler"),
    /**
     * 验证支付密码
     */
    VALIDATE_OTP("验证支付密码", "validateOtpBuryingHandler"),
    /**
     * 放款试算-1.0
     */
    TRIAL_SCHEME_V1("放款试算-1.0", "trialSchemeBuryingHandler"),
    /**
     * 放款试算-2.0
     */
    TRIAL_SCHEME_V2("放款试算-2.0", "trialSchemeBuryingHandler");

    private String desc;
    private String handler;

    UserLendBehaviorStepEnum(String desc, String handler) {
        this.desc = desc;
        this.handler = handler;
    }

    public String getDesc() {
        return desc;
    }

    public String getHandler() {
        return handler;
    }
}
