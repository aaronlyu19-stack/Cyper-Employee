package cn.caijiajia.channelcore.difference.liantong.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongRepayPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotNull(message = "沃支付借款订单编号不能为空")
    private String loanNo;
}
