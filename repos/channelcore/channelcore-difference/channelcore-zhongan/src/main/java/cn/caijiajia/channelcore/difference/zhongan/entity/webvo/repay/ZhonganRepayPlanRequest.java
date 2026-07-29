package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepayPlanRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "外部借款订单编号不能为空")
    private String loanOuterNo;
}
