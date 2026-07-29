package cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AqyRepaySubmitResponse extends DefaultResponseBody {

	private static final long serialVersionUID = -895881009586767551L;
	/**
	 * 银行预留手机号
	 */
	private String userMobile;

	@Builder(builderMethodName = "aqyRepaySubmitResponse")
	public AqyRepaySubmitResponse(String result , String reasonCode , String reasonMsg, String userMobile) {
		super(result,reasonCode,reasonMsg);
		this.setResult(result);
		this.setReasonCode(reasonCode);
		this.setReasonMsg(reasonMsg);
		this.setUserMobile(userMobile);
	}

}
