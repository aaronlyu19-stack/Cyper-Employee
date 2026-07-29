package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdLendTrialPlanResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 111112211222222311L;
    @JSONField(name = "peroid_no")
    private Integer periodNo;

    @JSONField(name = "repay_time")
    private Long repayTime;

    @JSONField(name = "repay_amount",serializeUsing = MoneyParser.class)
    private Integer repayAmount;

    @JSONField(name = "principal_amount",serializeUsing = MoneyParser.class)
    private Integer principalAmount;

    @JSONField(name = "other_fee",serializeUsing = MoneyParser.class)
    private Integer otherFee;

    @JSONField(name = "gross_interest",serializeUsing = MoneyParser.class)
    private Integer grossInterest;

    private String remark;


}
