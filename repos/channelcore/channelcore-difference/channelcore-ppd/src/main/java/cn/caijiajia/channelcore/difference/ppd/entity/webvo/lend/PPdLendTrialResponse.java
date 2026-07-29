package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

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
public class PPdLendTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 111121222222311L;
    @JSONField(name = "repay_amount", serializeUsing = MoneyParser.class)
    private Integer repayAmount;

    @JSONField(name = "principal_amount", serializeUsing = MoneyParser.class)
    private Integer principalAmount;

    @JSONField(name = "gross_interest", serializeUsing = MoneyParser.class)
    private Integer grossInterest;

    @JSONField(name = "receive_amount", serializeUsing = MoneyParser.class)
    private Integer receiveAmount;
    /**
     * 费用列表
     **/
    private List<PPdLendTrialFeeResponse> serviceFee;

    private String assetType;

    @JSONField(name = "fund_code")
    private Integer fundCode;

    /**
     * 还款计划表
     **/
    @JSONField(name = "repayment_plan")
    private List<PPdLendTrialPlanResponse> repayPlan;


}
