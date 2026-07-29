package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/8/3 17:42
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DxmLendTrialResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -3034605636298611125L;

    /**
     * 试算结果
     */
    private List<LoanTrialResult> loanTrialResultList;

    /**
     * 权益试算结果
     */
    private List<LoanTrialResult> primeLoanTrialResultList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanTrialResult implements Serializable {
        private static final long serialVersionUID = 137382868616337617L;
        /**
         * 应还总金额
         */
        private Long repaymentTotalAmount;

        /**
         * 应还总本金
         */
        private Long principalAmount;

        /**
         * 应还总利息
         */
        private Long interest;

        /**
         * 还款方式:
         * 21-等额本金
         * 22-等额本息
         */
        @Builder.Default
        private Integer repaymentMethod = 22;

        /**
         * 借据总期数
         */
        private Integer periods;

        /**
         * 借据起始日，yyyy-MM-dd
         */
        private String loanStartDate;

        /**
         * 借据截止日，yyyy-MM-dd
         */
        private String loanEndDate;

        /**
         * 综合年利率（百分比），保
         * 留两位小数，如 18.00 表示
         * 年利率 18.00%；无对应费
         * 用项返回 0.00
         */
        private String annualRate;

        /**
         * 还款计划
         */
        private List<RepaymentPlan> repaymentPlanList;

    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentPlan implements Serializable {

        private static final long serialVersionUID = -9148287949982531346L;

        /**
         * 还款期序
         */
        private Integer period;

        /**
         * 计息开始日期，yyyy-MM-dd
         */
        private String interestStartTime;

        /**
         * 计息结束日期，yyyy-MM-dd
         */
        private String interestEndTime;

        /**
         * 当期还款日期，yyyy-MM-dd
         */
        private String repaymentDate;

        /**
         * 应还当期总金额（单位：分）
         */
        private Long totalAmount;

        /**
         * 应还当期本金（单位：分）
         */
        private Long principalAmount;

        /**
         * 应还当期利息（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long interestAmount = 0L;

        /**
         * 应还当期手续费（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long chargeAmount = 0L;

        /**
         * 应还当期罚息（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long penaltyAmount = 0L;

        /**
         * 应还当期逾期费（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long overdueFeeAmount = 0L;

        /**
         * 应还当期违约金（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long violateFeeAmount = 0L;

        /**
         * 应还当期账户管理费（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long mgmtFeeAmount = 0L;

        /**
         * 应还当期服务费（单位：分），无对应费用项返回 0
         */
        @Builder.Default
        private Long serviceFeeAmount = 0L;
    }


}
