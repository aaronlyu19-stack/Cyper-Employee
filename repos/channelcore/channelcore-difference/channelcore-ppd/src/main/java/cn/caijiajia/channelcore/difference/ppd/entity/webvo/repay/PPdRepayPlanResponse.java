package cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay;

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
public class PPdRepayPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2131212123212121211L;
    @JSONField(name = "order_no")
    private String orderNo;

    @JSONField(name = "open_bank")
    private String openBank;

    @JSONField(name = "bank_card")
    private String bankCard;

    @JSONField(name = "can_prepay")
    private Integer canRepay;

    @JSONField(name = "can_prepay_time")
    private Long canPrepayTime;

    @JSONField(name = "repayment_plan")
    private List<RepaymentPlan> repaymentPlan;

    @JSONField(name = "order_rate")
    private Float orderRate;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentPlan {
        @JSONField(name = "period_no")
        private String periodNo;

        @JSONField(name = "due_time")
        private Long dueTime;

        @JSONField(name = "amount", serializeUsing = MoneyParser.class)
        private Integer amount;

        @JSONField(name = "principal_amount", serializeUsing = MoneyParser.class)
        private Integer principalAmount;

        @JSONField(name = "interest_fee", serializeUsing = MoneyParser.class)
        private Integer interestFee;

        @JSONField(name = "overdue_fee", serializeUsing = MoneyParser.class)
        private Integer overdueFee;

        @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
        private Integer otherFee;

        @JSONField(name = "paid_amount", serializeUsing = MoneyParser.class)
        private Integer paidAmount;

        @JSONField(name = "paid_principal_amount", serializeUsing = MoneyParser.class)
        private Integer paidPrincipalAmount;

        @JSONField(name = "paid_interest_fee", serializeUsing = MoneyParser.class)
        private Integer paidInterestFee;

        @JSONField(name = "paid_overdue_fee", serializeUsing = MoneyParser.class)
        private Integer paidOverdueFee;

        @JSONField(name = "paid_other_fee", serializeUsing = MoneyParser.class)
        private Integer paidOtherFee;

        @JSONField(name = "waiver_fee", serializeUsing = MoneyParser.class)
        private Integer waiverFee;

        @JSONField(name = "bill_status")
        private Integer billStatus;

        @JSONField(name = "settle_type")
        private Integer settleType;

        @JSONField(name = "pay_type")
        @Builder.Default
        private Integer payType = 5;

        @JSONField(name = "success_time")
        private Long successTime;

        @JSONField(name = "can_repay_time")
        private Long canRepayTime;

        private String remark;

        @JSONField(name = "is_able_defer")
        private Integer isAbleDefer;

    }

}
