package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xun.wang
 * @description OrderQueryRequest
 * @date 2020/7/21 1:52 下午
 */
@Data
@NoArgsConstructor
public class OrderQueryResponse extends DefaultResponseBody {
	private static final long serialVersionUID = -6502823118098006612L;
	private String userId;//合作方用户ID
    private String thirdOrderNo;;//合作方订单号
    private String orderStatus;//
}
