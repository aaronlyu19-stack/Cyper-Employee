package cn.caijiajia.channelcore.req;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * <strong>审核申请</strong>
 * 
 * @author shaowei.duan
 */
@Getter
@Setter
@NoArgsConstructor
public class GetPlanListRequest {

	@ApiModelProperty("小贷uid")
	private String uid;

	@ApiModelProperty("渠道")
	private String channel;

	@ApiModelProperty("小贷订单号")
	private String orderNo;

}
