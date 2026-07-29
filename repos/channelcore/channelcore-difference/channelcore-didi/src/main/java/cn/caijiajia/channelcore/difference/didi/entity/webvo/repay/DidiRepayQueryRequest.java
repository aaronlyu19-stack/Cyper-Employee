package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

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
public class DidiRepayQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "还款ID不能为空")
    private String repayOrderId;

    @NotBlank(message = "贷款ID不能为空")
    private String loanOrderId;
}
