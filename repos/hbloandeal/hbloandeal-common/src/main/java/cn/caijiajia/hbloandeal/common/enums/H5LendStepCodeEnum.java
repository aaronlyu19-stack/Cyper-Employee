package cn.caijiajia.hbloandeal.common.enums;

/**
 * h5 借款流程步骤信息
 *
 * @author huanghao
 */
public enum H5LendStepCodeEnum {

    TRY_LEND("借款款第一步--准入校验"),
    LEND_TRIAL("借款款第二步--借款试算"),
    PRE_LEND("借款款第三步--借款预提交"),
    SURE_LEND("借款款第四步--借款确认提交");
    private String describe;

    H5LendStepCodeEnum(String describe) {
        this.describe = describe;
    }

    public String getDescribe() {
        return describe;
    }
}
