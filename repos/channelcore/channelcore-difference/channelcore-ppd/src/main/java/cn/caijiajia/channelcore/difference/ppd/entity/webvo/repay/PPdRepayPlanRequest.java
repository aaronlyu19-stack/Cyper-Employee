package cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdRepayPlanRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -9138360259069859301L;

	@JSONField(name = "order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @JSONField(name = "loan_no")
    @NotBlank(message = "借据号不能为空")
    private String loanNo;
}
