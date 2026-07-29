package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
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
public class ZhonganRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String loanOuterNo;
    private String outerRepayNo;
    private Integer status;
    @JSONField(serializeUsing = MoneyParser.class)
    private int repayAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private int deductAmount;
    private Integer isPartDeduct;
    private List<RepayResultInfo> repayResultInfo;
    private String resultCode;
    private String resultMsg;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayResultInfo {
        private String repayPlanId;
        private String loanDate;
        private Integer status;
        private String repaymentTime;
        private String agreedRepayDate;
        private String latestRepayDate;
        private String forbidEarlyRepayDate;
        private Integer installmentNo;
        private Integer totalInstallmentNo;
        @JSONField(serializeUsing = MoneyParser.class)
        private int principal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int interest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int charge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int penalty;
        @JSONField(serializeUsing = MoneyParser.class)
        private int breachOverdue;
        @JSONField(serializeUsing = MoneyParser.class)
        private int breachEarlySettle;
        @JSONField(serializeUsing = MoneyParser.class)
        private int freeCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int freePrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int freeInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidPenalty;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidBreachOverdue;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaidBreachEarlySettle;
        private String isOverDue;
    }

}
