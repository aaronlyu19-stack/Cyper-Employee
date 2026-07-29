package cn.caijiajia.hbloandeal.aspect;

/**
 * Created by Terry on 2019/10/28.
 */
public enum BizScenario {
    LOAD_REPAY_DETAIL("loadRepayDetailSensorHandler"),
    LOAD_PACK_REPAY_LIST("loadPackRepayListSensorHandler"),
    DETAIL_REPAY_CHECK("detailRepayCheckSensorHandler"),
    PACK_REPAY_CHECK("packRepayCheckSensorHandler"),
    PACK_REPAY_V2_CHECK("packRepayV2CheckSensorHandler"),
    WECHAT_REPAY_SUBMIT("wechatRepaySubmitSensorHandler"),
    BANK_CARD_REPAY_SUBMIT("bankCardRepaySubmitSensorHandler"),
    BANK_CARD_REPAY_V2_SUBMIT("bankCardRepayV2SubmitSensorHandler"),
    DETAIL_REPAY_RESULT("repayResultSensorHandler"),
    PACK_REPAY_RESULT("repayResultSensorHandler");

    private String aspectHandlerName;

    BizScenario(String aspectHandlerName) {
        this.aspectHandlerName = aspectHandlerName;
    }

    public String getAspectHandlerName() {
        return aspectHandlerName;
    }
}
