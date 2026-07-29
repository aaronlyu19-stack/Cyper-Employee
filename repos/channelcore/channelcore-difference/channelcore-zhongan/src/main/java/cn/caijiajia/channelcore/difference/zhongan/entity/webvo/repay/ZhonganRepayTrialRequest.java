package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepayTrialRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "外部借款订单编号不能为空")
    private String loanOuterNo;

    @NotBlank(message = "还款试算时间不能为空")
    private String repayTrialDate;

    @NotNull(message = "还款期数不能为空")
    private List<Integer> installmentNos;
}
