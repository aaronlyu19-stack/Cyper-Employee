package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class YzfRepayPlanResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 2581838436543314468L;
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
        private int warrantyFee;
        private int interest;
        private int actPrincipal;
        private int actFee;
        private int actWarrantyFee;
        private int actInterest;
        private int reduceAmount = 0;
        private Integer billStatus;
        private String payType;
        private String remark;
    }
}
