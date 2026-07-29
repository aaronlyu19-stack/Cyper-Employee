package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoRepayPlanResponse {
    private static final long serialVersionUID = 259043089125833510L;
    private String partnerBusinessTime;
    private Map<String, List<RepaymentPlan>> repayPlanMap;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentPlan {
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
        public String convertPlanStatus(OrderPlanResp orderPlanResp) {
            //存在还款记录的情况下
            if (orderPlanResp.getRepaidAt() != null) {
                //提前结清
                if (orderPlanResp.getRepaidAt().before(orderPlanResp.getRepaymentDate()) && "PAY_OFF".equals(orderPlanResp.getLendStatus())) {
                    return "08";
                }
                //结清
                if ("PAY_OFF".equals(orderPlanResp.getLendStatus())) {
                    return "03";
                }
                //部分还清
                return "04";

            } else {
                if (new Date().after(orderPlanResp.getRepaymentDate())) {
                    return "05";
                }
                //未还
                return "00";
            }


        }

    }


}
