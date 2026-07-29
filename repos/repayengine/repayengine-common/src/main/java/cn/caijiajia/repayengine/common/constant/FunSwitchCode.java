package cn.caijiajia.repayengine.common.constant;


/**
 * 用于简单开关枚举
 *
 * @author liMingLiang
 * @date 2019-04-16
 */
public enum FunSwitchCode {

    /**
     * payment异步扣款开关
     */
    PAYMENT_ASYNC_REPAY(CommonSwitch.of("paymentAutoDeductAsync", false)),
    PAYMENT_SPLIT_AMOUNT(CommonSwitch.of("paymentSplitAmount", false)),
    YUECAI_INCOME_NOTIFY(CommonSwitch.of("yuecaiIncomeNotify", false)),
    REPAY_RESULT_MSG_ENHANCE(CommonSwitch.of("repayResultMsgEnhance", true)),
    WRITE_OFF_COUPON_BLEAR(CommonSwitch.of("writeOffCouponBlear", false)),
    DCP_V2_ENABLED(CommonSwitch.of("dcpV2", false)),
    DCP_FC_REPAY_TRIAL_V3_ENABLED(CommonSwitch.of("fcRepayTrialV3", true)),
    FOCUS_LOAN_CORE_REQ_LIMIT(CommonSwitch.of("focusLoanCoreReqLimit", false)),
    ;

    private IFunSwitch funSwitch;

    FunSwitchCode(IFunSwitch funSwitch) {
        this.funSwitch = funSwitch;
    }

    public IFunSwitch getSwitch() {
        return funSwitch;
    }
}
