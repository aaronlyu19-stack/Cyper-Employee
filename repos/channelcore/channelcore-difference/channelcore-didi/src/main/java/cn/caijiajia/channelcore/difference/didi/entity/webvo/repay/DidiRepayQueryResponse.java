package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String code;
    private String message;
    private String loanOrderId;
    private String repayOrderId;
    private String loanNumbers;
    private AmountInfo totalRepayAmountInfo;
    private Integer payType;
    private Integer payChannel;
    private String payChannelAccountId;
    private Integer status;
    private String repayTime;
    private String tranDate;
    private String tranSerNum;
    private Integer cutPeriodFlag;
    private List<RepayDetail> repayDetails;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetail {
        private int loanNumber;
        private AmountInfo repayAmountInfo;
        private Long payPenalty;
        private Integer paidOff;
        private Long interestBalance;
        private Long penaltyBalance;
    }
}
