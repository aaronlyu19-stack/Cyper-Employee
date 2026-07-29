package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiRepayTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "贷款ID不能为空")
    private String loanOrderId;

    @NotNull(message = "还款类型不能为空")
    private Integer repayType;//1-当期还款 2-提前结清

    private String loanNumbers;

    private Integer repayAmount;

    private String repayDate;
}
