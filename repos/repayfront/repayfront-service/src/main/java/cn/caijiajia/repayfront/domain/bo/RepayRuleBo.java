package cn.caijiajia.repayfront.domain.bo;

import lombok.*;

/**
 * Created by zengxiaojie on 2019/07/09.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RepayRuleBo {

    //====================单期还款================================================
    /**
     * 单期还款逾期plan-单期提交，即单期逾期非结清还款
     */
    private Boolean exceedRepay;
    /**
     * 单期还款当期到期plan-单期提交，即单期到期非结清还款
     */
    private Boolean expireRepay;
    /**
     * 单期还款当期plan-单期提前提交，即单期提前非结清还款
     */
    private Boolean earlyRepay;

    //====================多期还款================================================
    /**
     * 多期还款：不包含逾期的多期plan提交，即只包含提前还款的多期非结清还款
     */
    private Boolean multiRepayNotContainExceed;
    /**
     * 多期还款：只包含逾期的多期plan提交，即多期全都是逾期的非结清还款
     */
    private Boolean multiRepayOnlyExceed;
    /**
     * 多期还款：包含逾期、提前的多期plan提交，即包含逾期、提前还款的多期非结清还款
     */
    private Boolean multiRepayContainExceed;

    //====================单期结清================================================
    /**
     * 单期结清：只含最后一期的提前结清
     */
    private Boolean clearEarlyOnlyLastPlan;
    /**
     * 单期结清：只含最后一期的逾期结清
     */
    private Boolean clearExceedOnlyLastPlan;
    /**
     * 单期结清：只含最后一期的当期/还款日结清
     */
    private Boolean clearExpireOnlyLastPlan;

    //====================多期结清================================================
    /**
     * 多期结清：不包含逾期的多期结清
     */
    private Boolean clearNotContainExceed;
    /**
     * 多期结清：只包含逾期的多期结清，即全部是逾期的分期结清，
     */
    private Boolean clearOnlyContainExceed;
    /**
     * 多期结清：包含逾期的多期结清，即有未逾期的分期结清
     */
    private Boolean clearContainExceed;


    //====================其他规则================================================
    /**
     * 单期/多期结清：逾期后债转前全部还款,支持为false,不支持为true
     */
    private boolean afterOverdueBeforeDebtTransferRepay;

    /**
     * 对资结清前还款,支持为false,不支持为true
     */
    private boolean repayBeforeFundPayOff;

    /**
     * 逾期前部分还款，仅APP 还款适用，未配置时默认不支持（即 null = true）
     */
    private Boolean appBeforePartRepayExceed;
    /**
     * 逾期后债转前部分还款，仅APP 还款适用，未配置时默认不支持（即 null = true）
     */
    private Boolean appAfterPartRepayExceedBeforeDebtTransfer;
    /**
     * 债转后部分还款，仅APP 还款适用，未配置时默认不支持（即 null = true）
     */
    private Boolean appAfterDebtTransferPartRepay;

    //====================待梳理分类================================================
    /**
     * 当期plan-单期提前提交，时间限制
     */
    private Integer earlyRepayLimitDays;
    /**
     * 该订单放款成功日x日内不得还款对客message
     */
    private RepayLimitConf repayLimit;
    /**
     * 逾期后，支持修改金额后提交（部分扣款）
     */
    private Boolean partialRepaymentExpireRepay;
    /**
     * 逾期前，支持修改金额后提交（部分扣款）
     */
    private Boolean partialRepaymentEarlyRepay;
    /**
     * 正常还款支持部分还款
     */
    private Boolean supportPartRepayByNormalRepay;
    /**
     * 逾期还款支持部分还款
     */
    private Boolean supportPartRepayByOverdueRepay;
    /**
     * 当前借款订单有分期扔在还款中，资方未入账成功，再次提交还款,支持为false,不支持为true（线上还款检查）
     */
    private Boolean blockRepayBeforeDockingIncomeSuccess;
    /**
     * 有还款中分期，是否支持再次提交（线下/人工扣款），默认不支持
     */
    private Boolean stageInPayment;
    /**
     * 资金包是否结束： true-是，false-否 默认否
     */
    private Boolean fundPackageIsEnded;
    /**
     * 分期维度资方结清前支持部分还款,支持为false,不支持为true
     */
    private Boolean blockPartRepayUnclaimed;
    /**
     * 分期维度资方结清后支持部分还款,支持为false,不支持为true
     */
    private Boolean blockPartRepayClaimed;
    /**
     * 逾期前部分还款
     */
    private boolean beforePartRepayExceed;
    /**
     * 逾期后债转前部分还款,支持为false,不支持为true
     */
    private boolean afterPartRepayExceedBeforeDebtTransfer;
    /**
     * 债转后部分还款
     */
    private boolean afterDebtTransferPartRepay;
    /**
     * 多订单还款
     */
    private boolean multipleOrdersPartRepay;
    /**
     * 非最后一期的还款日结清
     */
    private boolean notLastRepaymentDateSettle;

    /**
     * 提前还当期后，再提前还下期
     * 支持为false,不支持为true
     */
    private boolean singlePeriodInterTemporalEarlyRepay;
    /**
     * 还款日部分还款
     * 线下&人工还款校验
     */
    private boolean repayDayPartRepay;
    /**
     * 对资结清后还款
     * 线下&人工还款校验
     */
    private boolean repayAfterFundPayOff;
    /**
     * 提前还款后订单结清
     */
    private boolean earlySettleAfterEarlyRepay;
    /**
     * 还款入口关闭
     * 线上还款校验
     */
    private boolean repayDegradation;
    /**
     * 还款入口关闭原因
     * 线上还款校验
     */
    private String repayDegradationComments;



    /**
     * 配置项变更校验逻辑灰度标识
     * 默认false，灰度内时未true
     */
    private boolean changeNewRuleGrayFlag = false;

}
