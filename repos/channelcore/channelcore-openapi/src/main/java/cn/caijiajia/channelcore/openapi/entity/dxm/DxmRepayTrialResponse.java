package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRepayTrialResponse implements Serializable {

    private static final long serialVersionUID = 7408624422750676977L;
    /**
     * 账务日期，yyyy-MM-dd
     */
    private String accountDate;
    /**
     * 放款确认日，yyyy-MM-dd
     */
    private String confirmDate;
    /**
     * 借据总本金，单位：分
     */
    private Long principalAmount;
    /**
     * 借据分期期数
     */
    private Integer periods;
    /**
     * 本次实际还款本金，单位：分
     */
    private Long realPrincipalAmount;
    /**
     * 本次实际还款利息，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realInterestAmount = 0L;
    /**
     * 本次实际还款手续费，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realChargeAmount = 0L;
    /**
     * 本次实际还款罚息，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realPenaltyAmount = 0L;
    /**
     * 本次实际还款逾期费，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realOverdueFeeAmount = 0L;
    /**
     * 本次实际还款违约金，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realViolateFeeAmount = 0L;
    /**
     * 本次实际还款账户管理费，单 位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realMgmtFeeAmount = 0L;
    /**
     * 本次实际还款服务费，单位：分，无对应费用项返回 0
     */
    @Builder.Default
    private Long realServiceFeeAmount = 0L;
    /**
     * 本次实际还款息费总和（上述 费用总和），单位：分，无对 应费用项返回 0
     */
    @Builder.Default
    private Long realFeesAmount = 0L;
    /**
     * 本次实际还款总金额，单位：分
     */
    private Long realRepaymentAmount;
    /**
     * 费用比例, 违约金费率，万分比
     */
    @Builder.Default
    private Long amountFraction = 0L;
    /**
     * 减免金额，单位：分，无对应 费用项返回 0
     */
    @Builder.Default
    private Long reduceAmount = 0L;
    /**
     * 计息天数（该笔试算应还利息 的计息天数），以下还款方式 必需：
     * 1-提前结清还款
     * 2-提前部分还款（按还款金额 冲销）
     * 3-提前还当期
     * 4-还款日还当期（正常还款）
     */
    private Long accruedInterestDays;

    /**
     * 还款计划，类型为 List，字段 参考 repaymentPlanInfo
     */
    private List<RepaymentPlanInfo> repaymentPlanList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentPlanInfo implements Serializable {

        private static final long serialVersionUID = 7653775116543570502L;

        /**
         * 还款期序，从 1 开始
         */
        private Integer period;
        /**
         * 分期计划状态 1-正常 2-逾期 3-已冲正（撤销） 4-已结清
         */
        private Integer status;

        /**
         * 分期计划到期日，yyyy-MM-dd
         */
        private String dueDate;

        /**
         * 应还当期总金额（含减免金 额），单位：分
         */
        private Long totalAmount;
        /**
         * 应还当期本金，单位：分
         */
        private Long principalAmount;
        /**
         * 应还当期利息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long interestAmount = 0L;
        /**
         * 应还当期手续费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long chargeAmount = 0L;
        /**
         * 应还当期罚息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long penaltyAmount = 0L;

        /**
         * 应还当期逾期费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long overdueAmount = 0L;
        /**
         * 应还当期违约金（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long violateAmount = 0L;
        /**
         * 应还当期服务费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long serviceAmount = 0L;

        /**
         * 应还当期账户管理费（含减免 金额），单位：分，无对应费 用项返回 0
         */
        @Builder.Default
        private Long managementAmount = 0L;

        /**
         * 已还当期总金额（含减免金 额），单位：分
         */
        private Long repaidTotalAmount;

        /**
         * 已还当期本金（含减免金 额），单位：分
         */
        private Long repaidPrincipalAmount;
        /**
         * 已还当期利息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidInterestAmount = 0L;
        /**
         * 已还当期手续费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidChargeAmount = 0L;
        /**
         * 已还当期罚息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidPenaltyAmount = 0L;
        /**
         * 已还当期逾期费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidOverdueAmount = 0L;
        /**
         * 已还当期违约金（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidViolateAmount = 0L;
        /**
         * 已还当期服务费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidServiceAmount = 0L;
        /**
         * 已还当期账户管理费（含减免 金额），单位：分，无对应费 用项返回 0
         */
        @Builder.Default
        private Long repaidManagementAmount = 0L;
    }

}
