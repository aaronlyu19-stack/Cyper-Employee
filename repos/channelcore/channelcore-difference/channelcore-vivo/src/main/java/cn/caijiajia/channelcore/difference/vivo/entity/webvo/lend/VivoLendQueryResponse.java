package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoLendQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = -8555714276046080177L;
    /**
     * 合作方提现流水号
     **/
    private String partnerTransRefNo;
    /**
     * 放款状态
     **/
    private String status;
    /**
     * 等待天数
     **/
    private Integer waitingDays;
    /**
     * 借据详细信息
     **/
    private LendQueryDebtDetail debtRecord;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendQueryDebtDetail {
        /**
         * vivo借据号
         **/
        private String transRefNo;
        /**
         * 合作方借据号
         **/
        private String partnerTransRefNo;
        /**
         * 借款金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer transAmt;
        /**
         * 分期数
         **/
        private Integer installTotalCnt;
        /**
         * 当前期数
         **/
        private Integer installCnt;
        /**
         * 放款时间
         **/
        private String loanTime;
        /**
         * 借款申请时间
         **/
        private String transTime;
        /**
         * 综合年化利率
         **/
        private String yearInterest;
        /**
         * 日利率
         **/
        private String dayInterest;
        /**
         * 年综合费率
         **/
        private String yearTotalFeeRate;
        /**
         * 年其他费率
         **/
        private String yearOtherFeeRate;
        /**
         * 日综合费率
         **/
        private String dayTotalFeeRate;
        /**
         * 日其他费率
         **/
        private String dayOtherFeeRate;
        /**
         * 借据状态
         **/
        private String status;
        /**
         * 还款计划列表
         **/
        private List<VivoLendQueryResponse.VivoLendQueryRepaymentPlan> repaymentPlanList;

    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VivoLendQueryRepaymentPlan {
        /**
         * vivo借据流水号
         **/
        private String transRefNo;
        /**
         * 总期数
         **/
        private Integer installTotalCnt;
        /**
         * 当期期数
         **/
        private Integer installCnt;
        /**
         * 应还总金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer totalAmt;
        /**
         * 实还总金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualTotalAmt = 0;
        /**
         * 减免总金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionTotalAmt = 0;
        /**
         * 应还本金金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer payPrincipalAmt = 0;
        /**
         * 实还本金金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualPayPrincipalAmt = 0;
        /**
         * 减免本金金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionPrincipalAmt = 0;
        /**
         * 应还利息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer payInteAmt = 0;
        /**
         * 实还利息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualPayInteAmt = 0;
        /**
         * 实还利息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionInteAmt = 0;
        /**
         * 应还罚息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer payFineInteAmt = 0;
        /**
         * 实还罚息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualPayFineInteAmt = 0;
        /**
         * 减免罚息金额
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionFineInteAmt = 0;
        /**
         * 应还手续费
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer payFee = 0;
        /**
         * 实还手续费
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualPayFee = 0;
        /**
         * 减免手续费
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionFee = 0;
        /**
         * 应还其他费用
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer payOtherAmt = 0;
        /**
         * 实还其他费用
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer actualPayOtherAmt = 0;
        /**
         * 减免其他费用
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reductionOtherAmt = 0;
        /**
         * 溢缴款
         **/
        @JSONField(serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer overpayment = 0;
        /**
         * 借款金额
         **/
        @Builder.Default
        private String payOffFlag = "N";
        /**
         * 还款日期
         **/
        private String payDate;
        private String actualPayTime;
        /**
         * 还款状态
         **/
        @Builder.Default
        private String payStatus = "00";
    }

}
