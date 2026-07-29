package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

@Data
public class VivoLendQueryRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 8741838347324719601L;
	/**用户ID**/
	private String openId;
	/**用户授信申请案件编号**/
	private String creditRefNo;
	/**vivo借款（交易）流水号**/
	private String transRefNo;
	
	public VivoLendQueryRequest(String openId, String creditRefNo, String transRefNo) {
		super();
		this.openId = openId;
		this.creditRefNo = creditRefNo;
		this.transRefNo = transRefNo;
	}

	public VivoLendQueryRequest() {
		super();
	}
	
	
}
