package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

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
public class LiantongRepayPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String loanNo;
    private String status;
    private String totalInstallmentNo;
    @JSONField(serializeUsing = MoneyParser.class)
    private int arrearsAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private int totalAmount;
    private List<RepayPlanInfo> repayPlanInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanInfo {
        private String repayPlanId;
        private String installmentNo;
        private String status;
        private String agreedRepayDate;
        private String latestRepayDate;
        @JSONField(serializeUsing = MoneyParser.class)
        private int totalAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private int principal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int interest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int breachOverdue;
        @JSONField(serializeUsing = MoneyParser.class)
        private int breachEarlySettle;
        @JSONField(serializeUsing = MoneyParser.class)
        private int charge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int guFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int arrearsAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private int arrearsGuFee;
        private String breachOver;
        private String isPreferential;
    }

}
