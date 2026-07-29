package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class VivoLendSubmitResponse extends RestFulResponseBody{
	private static final long serialVersionUID = -4706188022933188184L;
	/** 合作方处理流水号 **/
	private String partnerTransRefNo;
	/** vivo方交易流水号 **/
	private String transRefNo;
	/** 业务受理时间 **/
	private String partnerBusinessTime;

	public VivoLendSubmitResponse(String partnerTransRefNo, String transRefNo, String partnerBusinessTime) {
		super();
		this.partnerTransRefNo = partnerTransRefNo;
		this.transRefNo = transRefNo;
		this.partnerBusinessTime = partnerBusinessTime;
	}

	public VivoLendSubmitResponse() {
		super();
	}
}
