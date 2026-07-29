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
public class DxmRepayPlanResponse implements Serializable {


    private static final long serialVersionUID = -871224067168227033L;

    /**
     * 还款方式: 21-等额本金 22-等额本息
     */
    @Builder.Default
    private Integer repaymentMethod = 22;
    /**
     * 应还总金额（含减免金额），单位：分
     */
    private Long repaymentTotalAmount;
    /**
     * 借据状态 1-已放款（初始） 2-已部分还款 3-已冲正（撤销） 4-已结清
     */
    private Integer loanStatus;
    /**
     * 借据结清日期，借据状态为已 结清状态返回，yyyy-MM-dd
     */
    private String clearDate;
    /**
     * 借据起始日，yyyy-MM-dd
     */
    private String loanStartDate;
    /**
     * 借据截止日，yyyy-MM-dd
     */
    private String loanEndDate;
    /**
     * 逾期天数，未逾期不返回
     */
    private Integer overDueDays;
    /**
     * 逾期起始日，yyyy-MM-dd，未逾期不返回
     */
    private String overDueDate;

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
         * 借据下该分期结清日期，借据 状态为已结清状态返回，yyyy-MM-dd
         */
        private String clearDate;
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
        private Long chargeAmount= 0L;
        /**
         * 应还当期罚息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long penaltyAmount= 0L;

        /**
         * 应还当期逾期费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long overdueAmount= 0L;
        /**
         * 应还当期违约金（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long violateAmount= 0L;
        /**
         * 应还当期服务费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long serviceAmount= 0L;

        /**
         * 应还当期账户管理费（含减免 金额），单位：分，无对应费 用项返回 0
         */
        @Builder.Default
        private Long managementAmount= 0L;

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
        private Long repaidInterestAmount= 0L;
        /**
         * 已还当期手续费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidChargeAmount= 0L;
        /**
         * 已还当期罚息（含减免金额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidPenaltyAmount= 0L;
        /**
         * 已还当期逾期费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidOverdueAmount= 0L;
        /**
         * 已还当期违约金（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidViolateAmount= 0L;
        /**
         * 已还当期服务费（含减免金 额），单位：分，无对应费用 项返回 0
         */
        @Builder.Default
        private Long repaidServiceAmount= 0L;
        /**
         * 已还当期账户管理费（含减免 金额），单位：分，无对应费 用项返回 0
         */
        @Builder.Default
        private Long repaidManagementAmount= 0L;
    }

}
