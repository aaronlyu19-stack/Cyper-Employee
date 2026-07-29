package cn.caijiajia.channelcore.difference.jingdong.entity.mqdto;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRepaymentPlan;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongRepayengineResultNotifyBo extends JingdongRequestBody {
    private static final long serialVersionUID = 2581838436543314468L;
    private String bizCode;
    private String bizMsg;
    private String mhtRepaymentNo;
    private String repaymentNo;
    private String paymentNo;
    private String repaymentDealTime;
    private String repaymentDealStatus;
    private Integer repaymentAmount;
    private String repaymentPeriod;
    private Integer surplusRepaymentAmount;
    private Integer loanTotalAmount;
    private Integer loanSurplusAmount;
    /**
     * 是否结清
     * 1 结清
     * 0 未结清
     */
    private String isRepaymentSettle;
    private List<JingdongRepaymentPlan> repaymentPlanList;

}
