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
public class ZhonganRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String repayTrialDate;
    @JSONField(serializeUsing = MoneyParser.class)
    private int repayAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private int sumNeedRepayPrincipal;
    @JSONField(serializeUsing = MoneyParser.class)
    private int sumNeedRepayInterest;
    @JSONField(serializeUsing = MoneyParser.class)
    private int sumNeedRepayCharge;
    @JSONField(serializeUsing = MoneyParser.class)
    private int sumNeedRepayPenalty;
    private List<RepayPlanTrial> repayPlanTrial;
    private String repayType;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanTrial {
        private Integer installmentNo;
        private String agreedRepayDate;
        private String forbidEarlyRepayDate;
        @JSONField(serializeUsing = MoneyParser.class)
        private int principal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int rapaidPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int charge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int rapaidCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int interest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int rapaidInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int penalty;
        @JSONField(serializeUsing = MoneyParser.class)
        private int rapaidPenalty;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needPenalty;
        @JSONField(serializeUsing = MoneyParser.class)
        private int breach;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needBreach;
        @JSONField(serializeUsing = MoneyParser.class)
        private int earlyRepayBreach;
        @JSONField(serializeUsing = MoneyParser.class)
        private int needEarlyRepayBreach;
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
