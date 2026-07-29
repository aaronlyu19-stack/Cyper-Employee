package cn.caijiajia.channelcore.difference.yzf.entity.webvo.repay;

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
public class YzfRepayPlanRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message="第三方用户id不能为空")
    private String userId;

    @NotBlank(message="第三方订单号不能为空")
    private String thirdOrderNo;
}
