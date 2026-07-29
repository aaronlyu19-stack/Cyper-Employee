package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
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
public class VivoRepayQueryResponse {
    private static final long serialVersionUID = 259043089125833510L;
    private String openId;
    private String partnerBusinessTime;
    private RepaymentResult repaymentResult;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentResult {
        private String partnerRepayRefNo;
        private String repayRefNo;
        private String partnerBusinessTime;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayTotalAmt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayPrincipalAmt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayInteAmt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFineAmt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayPrepay;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayOtherAmt;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer overpayment;
        private String repaymentType;
        private String transStatus;
        private String resultDetail;
        private String failReason;
        private String bankCardId;
        private List<RepaymentResultDetail> repaymentLogResult;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentResultDetail {
        private String transRefNo;
        private Integer installCnt;
        private String orderStatus;
        private String planStatus;
        private String transCode;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayPrincipalAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayInteAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFineAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayFee = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayPrepayFee = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualPayOtherAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionPrincipalAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionInteAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionFineAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionFee = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer actualReductionOtherAmt = 0;
        @JSONField(serializeUsing = MoneyParser.class)
        private Integer overpayment = 0;

        public String convertPlanStatus(OrderPlanResp orderPlanResp) {
            //存在还款记录的情况下
            if (orderPlanResp.getLeftAmount() < orderPlanResp.getAmount()) {
                //提前结清
                if (orderPlanResp.getRepaidAt() != null && orderPlanResp.getRepaidAt().before(orderPlanResp.getRepaymentDate()) && "PAY_OFF".equals(orderPlanResp.getLendStatus())) {
                    return "08";
                }

                //部分还清
                if (orderPlanResp.getAmount() - orderPlanResp.getLeftAmount() < orderPlanResp.getAmount()) {
                    return "04";
                }
                //结清
                return "03";


            } else {
                if (!"M0".equals(orderPlanResp.getExceedStatus())) {
                    return "05";
                }
                //未还
                return "00";
            }


        }

    }


}
