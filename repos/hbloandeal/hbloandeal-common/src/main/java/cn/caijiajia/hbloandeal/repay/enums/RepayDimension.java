package cn.caijiajia.hbloandeal.repay.enums;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.repay.enums
 * @date:2020/9/6
 **/
public enum RepayDimension {
    REPAY_STAGE("分期制", "pendingRepayStageCheckSubmitService", "pendingRepayStageTrialService"),
    REPAY_BILL("账单制", "pendingRepayBillCheckSubmitService", "pendingRepayBillTrialService");

    RepayDimension(String desc, String checkMethod, String trialMethod) {
        this.desc = desc;
        this.checkMethod = checkMethod;
        this.trialMethod = trialMethod;
    }

    private String desc;
    private String checkMethod;
    private String trialMethod;

    public String getCheckMethod() {
        return checkMethod;
    }

    public String getTrialMethod() {
        return trialMethod;
    }

    public String getDesc() {
        return desc;
    }
}
