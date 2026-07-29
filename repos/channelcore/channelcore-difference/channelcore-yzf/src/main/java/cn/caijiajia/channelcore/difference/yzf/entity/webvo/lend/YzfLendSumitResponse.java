package cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class YzfLendSumitResponse extends cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody{
	private static final long serialVersionUID = 9209491552096250633L;

	@Builder(builderMethodName = "yzfLendSumitResponseBuilder")
	public YzfLendSumitResponse (String result , String reasonCode , String reasonMsg) {
		super(result,reasonCode,reasonMsg);
		this.setResult(result);
		this.setReasonCode(reasonCode);
		this.setReasonMsg(reasonMsg);
	} ;
}
