package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 13:50
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdRepayPlanResponse implements Serializable {
    private static final long serialVersionUID = -3576727866133425016L;

    /**
     * 借款金额
     * 单位：分
     */
    private Integer loanAmount;
    /**
     * 借款期数
     */
    private Integer termNum;
    /**
     * 订单状态
     * PAYING:正常还款中; OVERDUE:已逾期; PAYOFF:已结清
     */
    private String status;
    /**
     * 结清时间
     * 借款订单全部结清的时间（10位unix时间戳）
     */
    private Integer payoffTime;
    /**
     * 当期期次
     * 当期应还账单期次（对接还款API相关接口不能为空 ）
     */
    private Integer currentPeriod;
    /**
     * 当前是否可发起正常还款
     * 1:是；0:否 （对接还款API相关接口不能为空 ）
     */
    private Integer isCanRepay;
    /**
     * 当前是否可选择提前结清
     * 1:是；0:否 （对接还款API相关接口不能为空 ）
     */
    private Integer isCanAdvanceRepay;
    /**
     * 还款计划列表
     * 完整的还款计划信息 还款计划RepayPlanInfo
     */
    private List<RepayPlanInfo> repayPlanInfos;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanInfo {
        /**
         * 期数
         * 第几期
         */
        private Integer termNo;
        /**
         * 状态
         * PAYOFF:已结清;
         * OVERDUE:逾期;
         * PAYING:待还款；
         * PROCESSING:还款处理中;
         * PART_PAID：部分已还;
         * GRACE: 宽限期
         */
        private String termStatus;
        /**
         * 计划还款日期
         * yyyyMMdd
         */
        private String planRepayDate;
        /**
         * 计划还款总额
         */
        private Long planRepayAmount;
        /**
         * 计划还款本金金额
         */
        private Long planRepayPrincipal;
        /**
         * 计划还款息费金额
         */
        private Long planRepayInterest;
        /**
         * 计划应还手续费
         */
        private Long planRepayServiceFee;
        /**
         * 计划应还罚息
         */
        private Long planRepayOverdueInterest;
        /**
         * 计划应还融担费
         */
        private Long planRepayGuaranteeFee;
        /**
         * 计划应还滞纳金
         */
        private Long planRepayLateFee;
        /**
         * 计划应还提前结清违约金
         */
        private Long planViolateFee;


        /**
         * 计划应还资产管理服务费
         */
        private Long planRepayAmcServiceFee;

        /**
         * 计划应还资产管理服务费违约金
         */
        private Long planRepayAmcPenaltyFee;

        /**
         * 计划还款其他费用
         */
        private Long planRepayOtherFeeTotal;
        /**
         * 实际还款时间
         * 10位unix时间戳
         */
        private Integer paidTime;
        /**
         * 实际已还总额
         */
        private Long paidAmount;
        /**
         * 实际已还本金金额
         */
        private Long paidPrincipal;
        /**
         * 实际已还息费金额
         */
        private Long paidInterest;
        /**
         * 实际已还手续费
         */
        private Long paidServiceFee;
        /**
         * 实际已还罚息
         */
        private Long paidOverdueInterest;
        /**
         * 实际已还融担费
         */
        private Long paidGuaranteeFee;
        /**
         * 实际已还滞纳金
         */
        private Long paidLateFee;
        /**
         * 实际已还提前结清违约金
         */
        private Long paidViolateFee;

        /**
         * 实际已还资产管理服务费
         */
        private Long paidAmcServiceFee;

        /**
         * 实际已还资产管理服务费违约金
         */
        private Long paidAmcPenaltyFee;

        /**
         * 实际已还其他费用
         */
        private Long paidOtherFeeTotal;
        /**
         * 减免金额
         */
        private Long reduceFee;
        /**
         * 提前结清违约金
         */
        private Long violateFee;
        /**
         * 还款类型
         * 1:线上还款；
         * 2:线下还款；
         * 3:批扣还款
         * （PAYOFF状态不可空）
         */
        private Integer repayType;
        /**
         * 还款方式
         * N:正常还款
         * A:提前还当期
         * S:提前结清
         * E:逾期还款
         * P:部分还款
         * O:线下还款 （PAYOFF状态不可空）
         */
        private String repayMode;
        /**
         * 逾期天数
         * 默认0
         */
        private Integer exceedDays;
        /**
         * 是否逾期
         * 1是 0否（待废弃，需返回逾期天数）
         */
        private Integer isOverdue;
        /**
         * 是否是提前还款
         * 1是 0否（待废弃，还款方式已包含）
         */
        private Integer isPreRepay;
        /**
         * 剩余应还总金额
         */
        private Long payableAmount;
        /**
         * 剩余应还还款本金
         */
        private Long payablePrincipal;
        /**
         * 剩余应还还款利息
         */
        private Long payableInterest;
        /**
         * 剩余应还手续费
         */
        private Long payableServiceFee;
        /**
         * 剩余应还罚息
         */
        private Long payableOverdueInterest;
        /**
         * 剩余应还融担费
         */
        private Long payableGuaranteeFee;
        /**
         * 剩余应还滞纳金
         */
        private Long payableLateFee;
        /**
         * 剩余应还提前结清违约金
         */
        private Long payableViolateFee;
        /**
         * 剩余应还资产管理服务费
         */
        private Long payableAmcServiceFee;

        /**
         * 剩余应还资产管理服务费违约金
         */
        private Long payableAmcPenaltyFee;

        /**
         * 剩余应还其他费用总额
         */
        private Long payableOtherFeeTotal;

        /**
         * AMC资产管理费减免金额
         */
        private Long amcReduceFee;

    }

}
