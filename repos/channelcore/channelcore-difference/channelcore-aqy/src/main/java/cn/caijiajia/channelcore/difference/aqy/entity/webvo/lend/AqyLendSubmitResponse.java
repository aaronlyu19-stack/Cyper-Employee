package cn.caijiajia.channelcore.difference.aqy.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AqyLendSubmitResponse extends DefaultResponseBody {
	private static final long serialVersionUID = 164392128617382224L;
	/**
	 * 银行预留手机号
	 */
	private String userMobile;

	@Builder(builderMethodName = "aqyLendSubmitResponseBuilder")
	public AqyLendSubmitResponse(String result , String reasonCode , String reasonMsg, String userMobile) {
		super(result,reasonCode,reasonMsg);
		this.setResult(result);
		this.setReasonCode(reasonCode);
		this.setReasonMsg(reasonMsg);
		this.setUserMobile(userMobile);
	}
}
