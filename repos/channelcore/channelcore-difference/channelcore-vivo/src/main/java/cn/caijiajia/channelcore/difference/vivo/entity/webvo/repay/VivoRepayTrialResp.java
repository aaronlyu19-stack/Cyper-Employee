package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class VivoRepayTrialResp extends DefaultResponseBody {
    private static final long serialVersionUID = 477043089813766510L;

    private List<RepayTrialResponseInfo> repayTrialResponseInfoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayTrialResponseInfo{
        private static final long serialVersionUID = 477043089813733510L;
        private String userId;
        private String thirdOrderNo;
        private int amount;
        private int principal;
        private int fee;
        private int warrantyFee;
        private int interest;
        private int lateFee;
        private int prepaymentFee;
        private String remark;
    }

}
