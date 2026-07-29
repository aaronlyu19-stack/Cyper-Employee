package cn.caijiajia.channelcore.difference.bairong.entity.webvo.repay;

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
public class BairongRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private Integer status;
    private String remark;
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

}
