package cn.caijiajia.channelcore.entity.webvo.defaults;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * @author xun.wang
 * @description OrderQueryRequest
 * @date 2020/7/21 1:52 下午
 */
@Data
public class OrderQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -3479585311372594882L;
	@NotBlank(message = "合作用户id不能为空")
    private String userId;//合作方用户ID
    @NotBlank(message = "合作方订单号不能为空")
    private String thirdOrderNo;;//合作方订单号

    private String channel;

}
