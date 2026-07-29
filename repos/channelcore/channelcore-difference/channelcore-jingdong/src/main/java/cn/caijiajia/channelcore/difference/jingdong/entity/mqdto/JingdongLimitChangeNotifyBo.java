package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongLimitChangeNotifyBo extends JingdongRequestBody {
    private static final long serialVersionUID = 8648405618655943861L;
    private String changeType;
    private String applyNo;
    private String userId;
    private String supportPeriodBefore;
    private String supportPeriodAfter;
    private Integer totalAmountBefore;
    private Integer totalAmount;
    private Integer loanSurplusAmount;
    private String notifyType;
    private Integer changeAmount;
    private String changeTime;
    private String changeOperator;
    private String expiryTime;
    private String annualRateBefore;
    private String annualRate;
    private String dailyInterestRateBefore;
    private String dailyInterestRate;
}
