package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.userinfo;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongQueryUserInfoResponse extends JingdongBizInfo {
    private static final long serialVersionUID = 18501538437814289L;

    private String type;
    private String supportPeriod;
    private Integer loanTotalAmountBefore;
    private Integer loanTotalAmount;
    private Integer loanSurplusAmount;
    private String expiryTime;
    private String creditAmtStatus;
    private String annualRateBefore;
    private String annualRate;
    private String dailyInterestRateBefore;
    private String dailyInterestRate;
    private String overdueInterestRate;

}
