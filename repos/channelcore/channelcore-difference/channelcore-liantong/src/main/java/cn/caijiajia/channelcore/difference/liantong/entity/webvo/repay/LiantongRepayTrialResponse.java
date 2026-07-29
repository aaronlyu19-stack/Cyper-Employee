package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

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
public class LiantongRepayTrialResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String repayTrialDate;
    @JSONField(serializeUsing = MoneyParser.class)
    private int repayAmount;
    @JSONField(serializeUsing = MoneyParser.class)
    private int principal;
    @JSONField(serializeUsing = MoneyParser.class)
    private int repayInterest;
    @JSONField(serializeUsing = MoneyParser.class)
    private int charge;
    @JSONField(serializeUsing = MoneyParser.class)
    private int guFee;
    @JSONField(serializeUsing = MoneyParser.class)
    private int breachOverdue;
    @JSONField(serializeUsing = MoneyParser.class)
    private int breachEarlySettle;
    @JSONField(serializeUsing = MoneyParser.class)
    private int otherCharge;
    private String sms;

}
