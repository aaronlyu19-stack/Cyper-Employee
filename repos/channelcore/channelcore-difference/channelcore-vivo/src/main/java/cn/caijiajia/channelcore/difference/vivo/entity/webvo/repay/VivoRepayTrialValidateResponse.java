package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoRepayTrialValidateResponse {
    private static final long serialVersionUID = 259043089125833510L;
    private String transRefNo;
    private String partnerTransRefNo;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer transAmt;
    private Integer installTotalCnt;
    private Integer installCnt;
    private String loanTime;
    private String transTime;
    private String yearInterest;
    private String dayInterest;
    private String yearTotalFeeRate;
    private String yearOtherFeeRate;
    private String dayTotalFeeRate;
    private String dayOtherFeeRate;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer minimumRepay;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayRepayAmt;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayPrincipalAmt;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayInteAmt;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayFineInteAmt;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayFee;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayPrepayFee;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer surplusPayOtherAmt;
    private String orderStatus;
    private String overdueReason;
    private List<RepaymentPlan> repaymentPlanList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentPlan{
        private String transRefNo;
        private Integer installTotalCnt;
        private Integer installCnt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer totalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualTotalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionTotalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer payPrincipalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayPrincipalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionPrincipalAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer payInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer payFineInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFineInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionFineInteAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer payFee=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFee=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionFee=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer payOtherAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayOtherAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer reductionOtherAmt=0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer overpayment=0;
        private String payOffFlag;
        private String actualPayTime;
        private String billDay;
        private String payDate;
        private String actualRepayTime;
        private String payStatus;

    }

}
