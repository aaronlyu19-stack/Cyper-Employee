package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TcfqRepaySumitResponse extends DefaultResponseBody {

	private static final long serialVersionUID = -4194707874212101875L;

	/**
	 * 银行预留手机号
	 */
	private String userMobile;

	@Builder(builderMethodName = "tcfqRepaySumitResponse")
	public TcfqRepaySumitResponse(String result , String reasonCode , String reasonMsg, String userMobile) {
		super(result,reasonCode,reasonMsg);
		this.setResult(result);
		this.setReasonCode(reasonCode);
		this.setReasonMsg(reasonMsg);
		this.setUserMobile(userMobile);
	}
}
