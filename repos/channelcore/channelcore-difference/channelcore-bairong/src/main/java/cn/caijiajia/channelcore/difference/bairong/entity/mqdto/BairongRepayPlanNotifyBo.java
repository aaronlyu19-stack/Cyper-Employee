package cn.caijiajia.channelcore.difference.bairong.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class BairongRepayPlanNotifyBo  extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private Integer loanId;
    private String remark;
    private List<RepayPlan> repayPlan;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlan {
        private Integer status;
        private Integer periodNo;
        private Integer repaymentType;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayPenaltyInt;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayBreakFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayOtherCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repaySvcFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int repayGuaranteeFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayAmount;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayPrincipal;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayInterest;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayPenaltyInt;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayBreakFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayOtherCharge;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepaySvcFee;
        @JSONField(serializeUsing = MoneyParser.class)
        private int alreadyRepayGuaranteeFee;
        private Long dueTime;
        private Long canRepayTime;
        private Long successTime;
    }

}
