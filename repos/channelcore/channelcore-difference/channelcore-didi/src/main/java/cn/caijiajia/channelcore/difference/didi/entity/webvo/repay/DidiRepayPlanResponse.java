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
public class DidiRepayPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 259043089125833510L;
    private Integer totalCount;
    private List<LoanOrder> loanOrderList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanOrder {
        private String loanOrderId;
        private Integer overdueFlag;
        private Integer totalDuration;
        private AmountInfo loanAmountInfo;
        private AmountInfo needPayAmountInfo;
        private String loanOrderTime;
        private String loanIssueTime;
        private Integer interestType;
        private Long dailyInterestRate;
        private Long dailyPenaltyRate;
        private Long yearInterestRate;
        private Long yearPenaltyRate;
        private List<RepayPlan> repayPlanList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan {
        private String loanOrderId;
        private Integer durationNum;
        private String planBeginTime;
        private String planEndTime;
        private AmountInfo needPayAmountInfo;
        private Integer clearFlag;
        private Integer overdueFlag;
        private Integer repayable;
        private Integer overdueDays;
    }

}
