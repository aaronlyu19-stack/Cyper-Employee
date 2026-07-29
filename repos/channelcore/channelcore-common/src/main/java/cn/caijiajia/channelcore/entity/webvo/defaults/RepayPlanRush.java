package cn.caijiajia.channelcore.entity.webvo.defaults;

import java.util.List;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayPlanRush extends RestFulRequestBody {
	private static final long serialVersionUID = 6932938920879999481L;
	private String result;
    private String reasonCode;
    private String reasonMsg;
    private String userId;
    private String thirdOrderNo;
    private String cardNo;
    private Integer canPrepay;
    private Long canPrepayTime;
    private List<RepayPlanRush.PlanResponse> repayPlans;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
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
        private int lateFee;
        private int prepaymentFee;
        private int actPrincipal;
        private int actFee;
        private int actWarrantyFee;
        private int actInterest;
        private int actLateFee;
        private int actPrepaymentFee;
        private Integer billStatus;
        private String payType;
        private String remark;
    }
}
