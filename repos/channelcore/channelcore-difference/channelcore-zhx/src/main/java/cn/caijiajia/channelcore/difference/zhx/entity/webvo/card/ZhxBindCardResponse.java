package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ZhxBindCardResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 1L;

	/**
	 * 绑卡状态，Y，N
	 */
	private String signStatus;

	/**
	 * 用户id
	 */
	private String userId;

	/**
	 * 绑卡短信流水号
	 */
	private String seqNo;


}
