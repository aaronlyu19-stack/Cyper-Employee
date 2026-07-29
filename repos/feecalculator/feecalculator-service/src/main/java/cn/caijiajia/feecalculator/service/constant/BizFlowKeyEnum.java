package cn.caijiajia.feecalculator.service.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * bizflow流程bizkey
 *
 */
@AllArgsConstructor
@Getter
@Deprecated
public enum BizFlowKeyEnum {

    REPAY_TRIAL_ORDER_V3("fc-repayTrialV3-order","PF-feecalculatorfc-repayTrialV3-order_migrate","还款试算V3-订单制"),
    REPAY_TRIAL_BILL_V3("fc-repayTrialV3-bill","PF-feecalculatorfc-repayTrialV3-bill_migrate","还款试算V3-账单制"),
    REPAY_TRIAL_V2("fc-repaymentTrial", "PF-feecalculatorfc-repaymentTrial_migrate", "还款试算V2"),
    INCOME_TRIAL_V2("fc-repayIncomeTrial","PF-feecalculatorfc-repayIncomeTrial_migrate","入账试算V2"),
    LEND_TRIAL_HEAVY_ASSETS("PF-20210325160717","PF-feecalculator20210325160717_migrate","借款流程-主流程-重资产-借款试算"),
    LEND_TRIAL_LIGHT_ASSETS("PF-20210817162436","PF-feecalculator20210817162436_migrate","借款流程-主流程-轻资产-借款试算"),
    LEND_TRIAL_HEAVY_ASSETS_SPARKLING("PF-20210608172326","PF-feecalculator20210608172326_migrate","借款流程-主流程-重资产-借款试算Sparkling版本"),
    REPAY_TRIAL_VIRTUALLY_V3("fc-repayTrialV3-virtually","PF-feecalculator2023-08-021690946786551","还款试算V3-虚拟订单制还款试算"),
    ;

    private String v14;
    private String v15;
    private String desc;

}
