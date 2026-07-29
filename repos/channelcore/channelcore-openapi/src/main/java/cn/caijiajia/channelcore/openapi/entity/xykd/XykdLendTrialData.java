package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 借款实时查询结果
 *
 * @author shaowei.duan
 * @date 2025-07-28
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdLendTrialData implements Serializable {
    private static final long serialVersionUID = -3267727554483026411L;
    /**
     * 应还总额
     */
    private Integer shouldRepayAmount;
    /**
     * 应还本金总额
     */
    private Integer shouldRepayPrincipal;
    /**
     * 应还利息总额
     */
    private Integer shouldRepayInterest;
    /**
     * 应还其他费用总额
     */
    private Integer shouldRepayOtherFee;
    /**
     * 资金通道模式
     */
    private String loanFundMode;
    /**
     * 还款计划列表
     */
    private List<RepayPlan> repayPlanItems;
    /**
     * 权益包信息
     */
    private BenefitInfo benefitInfo;
    /**
     * 权益要款的试算还款计划列表
     */
    private List<RepayPlan> benefitRepayPlanList;

    /**
     * 权益对象
     *
     * @author shaowei.duan
     * @date 2025-07-29
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BenefitInfo {
        /**
         * 权益包展示状态
         * 0:不需要展示、1:需要开通-不强制
         */
        @Builder.Default
        private Integer benefitShowStatus = 1;
        /**
         * 权益包id
         */
        private String benefitId;
        /**
         * 权益包名称
         */
        private String benefitName;
        /**
         * 权益包总价格
         */
        private Long benefitPrice;
        /**
         * 权益包分期支付总期数
         */
        @Builder.Default
        private Integer benefitInstalmentPeriod = 1;
        /**
         * 权益明细说明页面地址
         */
        private String benefitExplainPage;
        /**
         * 权益包总价值（票面金额）
         */
        private Long benefitFaceValue;
        /**
         * 权益包立省金额
         */
        private Long benefitSaveAmount;
    }

    /**
     * 分期计划
     *
     * @author shaowei.duan
     * @date 2025-07-29
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan {
        /**
         * 期数
         */
        private Integer period;
        /**
         * 本期应还款日期
         */
        private String repayDate;
        /**
         * 本期应还款总额
         */
        private Integer planRepayAmount;
        /**
         * 本期应还本金金额
         */
        private Integer planRepayPrincipal;
        /**
         * 本期应还息费
         */
        private Integer planRepayInterest;
        /**
         * 本期应还其他费用
         */
        private Integer planRepayOtherFeeTotal;

        /**
         * 本期应还资产管理服务费
         */
        private Integer planRepayAmcServiceFee;
    }
}
