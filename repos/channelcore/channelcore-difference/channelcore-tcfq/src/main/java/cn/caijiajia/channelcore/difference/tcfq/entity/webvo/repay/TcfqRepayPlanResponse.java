package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class TcfqRepayPlanResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -7078622259219272752L;
    private String userId;
    private String thirdOrderNo;
    private Integer canPrepay;
    private Long canPrepayTime;
    private List<PlanResponse> repayPlans;

    @Data
    @NoArgsConstructor
    public static class PlanResponse {
        private Integer periodNo;
        private Long startTime;
        private Long dueTime;
        private Long payOffTime;
        private int amount;
        private int actAmount;
        private int principal;
        private int fee;
        private int warrantyFee = 0;
        private int interest = 0;
        private int lateFee = 0;
        private int prepaymentFee = 0;
        private int actPrincipal = 0;
        private int actFee = 0;
        private int actWarrantyFee = 0;
        private int actInterest = 0;
        private int actLateFee = 0;
        private int actPrepaymentFee = 0;
        private Integer billStatus;
        private String payType;
        private String remark;
    }
}
