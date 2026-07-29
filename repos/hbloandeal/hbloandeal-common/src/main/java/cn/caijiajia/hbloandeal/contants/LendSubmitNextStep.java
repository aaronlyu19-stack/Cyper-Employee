package cn.caijiajia.hbloandeal.contants;

import lombok.Getter;

/**
 * 借款三四步动作
 * @author wangtingting
 * */
public enum LendSubmitNextStep {
    /** 借款三四步动作*/
    FURTHER_INFO("补充资料"),
    SHOW_PBC_AGREEMENT("人行查询"),
    FACE_RECOGNITION("人脸识别"),
    OPEN_ACCOUNT("开户"),
    TRANSACTION_CODE("动码"),
    CONFIRM_LEND("借款确认"),
    OPEN_ACCOUNT_V2("新开户：大地"),
    NEXT_STEP_CONTACT_SUPPLEMENT("补通讯录"),
    NEXT_STEP_CONFIRM_TOOLTIP("补件相关确认框"),
    NEXT_STEP_ALERT_TOOLTIP("补件相关提示框"),
    NEXT_STEP_SUPPLEMENT_LIST("贷中补件列表页"),
    NEXT_STEP_SECURITY_LEND("反欺诈校验"),
    NEXT_STEP_LIGHT_H5_LEND_LOCATION("轻资产H5借款所在地"),
    NEXT_STEP_BLOCK_CONFIRM_TOOLTIP("阻断确认框"),
    NEXT_STEP_BLOCK_ALERT_TOOLTIP("阻断提示框"),
    NEXT_STEP_TOAST_TOOLTIP("补件TOAST引导"),
    NEXT_STEP_RETRY_CONFIRM_TOOLTIP("试算重试确认框"),
    NEXT_STEP_AUTO_RETRY_TRIAL_SCHEME("自动试算重试");


    @Getter
    private String caption;

    LendSubmitNextStep(String caption) {
        this.caption = caption;
    }

    public static boolean isFurtherInfo(String value) {
        return FURTHER_INFO.name().equals(value);
    }

    public static boolean isFurtherInfo(LendSubmitNextStep value) {
        return FURTHER_INFO.equals(value);
    }

    public static boolean isOpenAccount(String value) {
        return OPEN_ACCOUNT.name().equals(value);
    }

    public static boolean isOpenAccount(LendSubmitNextStep value) {
        return OPEN_ACCOUNT.equals(value);
    }

    public static boolean isFaceRecognition(String value) {
        return FACE_RECOGNITION.name().equals(value);
    }

    public static boolean isFaceRecognition(LendSubmitNextStep value) {
        return FACE_RECOGNITION.equals(value);
    }

    public static boolean isTransactionCode(String value) {
        return TRANSACTION_CODE.name().equals(value);
    }

    public static boolean isTransactionCode(LendSubmitNextStep value) {
        return TRANSACTION_CODE.equals(value);
    }

    public static boolean isConfirmLend(String value) {
        return CONFIRM_LEND.name().equals(value);
    }

    public static boolean isConfirmLend(LendSubmitNextStep value) {
        return CONFIRM_LEND.equals(value);
    }

}
