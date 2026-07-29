package cn.caijiajia.feecalculator.common.constant;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.collect.Lists;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author lujie
 * @desc全局常量
 * @date 2019-04-16 14:22:17
 */
public class Constants {
    //会计年份天数-360天
    public static final int ACCOUNTING_YEAR_DAYS_360 = 360;
    //小贷计提利息/（美国信托）信托计提利息的未冲销金额共享变量名称
    public static final String SHARDED_ACCRUED_INTEREST_UNWRITEOFF_AMT = "AccruedInterestUnWriteOffAmt";

    //资产类型常量
    public static final String FUND_TYPE_LOAN_AID = "LoanAid";
    public static final String FUND_TYPE_XIAO_DAI = "XiaoDai";
    public static final String FUND_TYPE_TRUST = "Trust";

    //CONFIG KEY
    //提前结清时利息是否重新计算
    public static final String CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY =
            "isFeeRecalcWhenEarlyRepay";
    //提前结清时提前结清手续费是否重新计算
    public static final String CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY =
            "isEarlySettleFeeRecalcWhenEarlyRepay";
    //提前结清时相关费用是否对客减免
    public static final String CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY =
            "isReduceForCustomerWhenEarlyRepay";
    //提前结清时提前结清手续费收取比例
    public static final String CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY =
            "earlySettleFeeRatioWhenEarlyRepay";
    //CONFIG VALUE
    public static final String TRUE = "True";

    public static final String FALSE = "False";

    /**
     * 资方hold账标识，只要订单曾经hold过账，标记就会一直记成存在
     */
    public static final String FUND_TAG_HOLD = "HOLD";

    public static final BigDecimal HIGHEST_IRR = new BigDecimal("0.3599");

    public static final String LEND_TRIAL = "lendTrial";

    public static final List<ComponentsEnum> ALL_COMPONENTS_ENUMS = Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE
            , ComponentsEnum.WARRANTY_FEE, ComponentsEnum.INTEREST, ComponentsEnum.LATE_FEE
            , ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.COMPOUND_INTEREST);

    public static final List<SubComponentsEnum> ALL_SUB_WARRANTY_COMPONENTS_ENUMS = Lists.newArrayList(SubComponentsEnum.WARRANTY_FEE_IN,SubComponentsEnum.WARRANTY_FEE_OUT);

    /**
     * 终态termStatus
     */
    public static final List<TermStatus> TERM_STATUS_ENUM_LIST = Lists.newArrayList(TermStatus.S, TermStatus.A, TermStatus.R);
    public static final String CYCLE_TRIAL_BY_SCENE = "cycleTrialByScene";
    /**
     * 入参extInfo参数
     */
    public static final String TRIAL_MODE = "trialMode";
    /**
     * 终态termStatus
     */
    public static final List<String> TERM_STATUS_STR_LIST = Lists.newArrayList(TermStatus.S.name(), TermStatus.A.name(), TermStatus.R.name());

    public static final String SOLD_TAG = "SOLD";
    public static final String PRE_SOLD_TAG = "PRE_SOLD";

    public static final String LEND_TRIAL_SPARKLING = "lendTrialSparkling";

    public static final String LEND_TRIAL_LIGHT_ASSET = "lendTrialLightAsset";

    public static final String REPAYMENT_TRIAL = "repaymentTrial";

    public static final String REPAYMENT_TRIAL_V3 = "repaymentTrialV3";
    public static final String REPAYMENT_TRIAL_V4 = "repaymentTrialV4";

    public static final String REPAYMENT_BILL_TRIAL_V3 = "repaymentBillTrialV3";
    public static final String REPAYMENT_BILL_TRIAL_V4 = "repaymentBillTrialV4";

    public static final String REPAY_INCOME_TRIAL = "repayIncomeTrial";

    // bt随借随还产品
    public static final String BT_ANY_REPAY_PRODUCT_CD = "BALANCE_TRANSFER_ANY_REPAY";
    // cash随借随还产品
    public static final String CH_ANY_REPAY_PRODUCT_CD = "CASH_ANY_REPAY";
    // 随借随还默认提前结清规则
    public static final String ANY_REPAY_EARLY_SETTLE_RULE = "EARLY_SETTLE_BY_DAY";
    // 直销默认退款配置
    public static final String DS_REFUND_RULE = "NO_THROUGH_INTEREST";
    //byOrder还款金额累加变量金额
    public static final Integer BY_ORDER_VARIABLE_AMOUNT = 300000;



    // 动态视图埋点
    public static final String SCENE_KEY = "scene";
    public static final String BIZ_FLOW_BIZ_SERIAL = "bizflowBizSerial";

    public static final String HEAVY_LOAN_TRIAL = "00001";
    public static final String HEAVY_REPAY_TRIAL = "11207";
    public static final String HEAVY_REFUND_TRIAL = "12103";
}
