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
public class DidiRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String loanOrderId;
    private AmountInfo totalRepayAmountInfo;
    private List<RepayDetail> repayDetails;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetail {
        private int loanNumber;
        private AmountInfo repayAmountInfo;
    }


}
