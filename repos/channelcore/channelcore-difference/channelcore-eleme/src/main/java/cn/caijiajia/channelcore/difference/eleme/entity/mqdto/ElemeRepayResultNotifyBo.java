package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class ElemeRepayResultNotifyBo extends RestFulRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String userId;
    private String loanOrderNo;
    private String repaymentTime;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repaymentAmount;
    private String repaymentOrderNo;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repaymentInterest;
    @JSONField(serializeUsing = MoneyParser.class)
    private Integer repaymentPenaltyInterest;
}
