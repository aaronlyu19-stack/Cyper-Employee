package cn.caijiajia.channelcore.entity.webvo.defaults.userinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

/**
 * 用户欠款查询
 */
@Data
public class UserDebtQueryRequest extends RestFulRequestBody {

	private static final long serialVersionUID = 8874897375099615523L;
	/**
	 * 渠道方用户id
	 */
	private String userId;


	/**
	 * 渠道订单号
	 */
	private String thirdOrderNo;


}
