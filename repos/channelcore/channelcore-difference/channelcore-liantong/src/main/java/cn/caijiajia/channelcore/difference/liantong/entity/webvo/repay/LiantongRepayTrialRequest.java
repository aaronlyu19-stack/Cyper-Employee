package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongRepayTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "沃支付借款订单号不能为空")
    private String loanNo;

    @NotBlank(message = "还款期数不能为空")
    private String installmentNos;

    private String repayPlanId;

    @NotBlank(message = "还款类型不能为空")
    private String repayType;
}
