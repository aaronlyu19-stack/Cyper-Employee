package cn.caijiajia.payment.form;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;

import javax.validation.constraints.NotNull;

/**
 * 
 * <p>Title:ReconQueryForm </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author chencheng
 * @date 2017年2月8日下午4:20:27
 */
public class ReconQueryForm {
	
	@NotNull
	private String start;
	
	@NotNull
	private String end;
	
	private ThirdPartyChannel channel;

	private String merchId;

	public String getStart() {
		return start;
	}

	public void setStart(String start) {
		this.start = start;
	}

	public String getEnd() {
		return end;
	}

	public void setEnd(String end) {
		this.end = end;
	}

	public ThirdPartyChannel getChannel() {
		return channel;
	}

	public void setChannel(ThirdPartyChannel channel) {
		this.channel = channel;
	}

	public String getMerchId() {
		return merchId;
	}

	public void setMerchId(String merchId) {
		this.merchId = merchId;
	}
	
	
}
