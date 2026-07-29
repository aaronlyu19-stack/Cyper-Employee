package cn.caijiajia.channelcoreapi.domain.lend;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLoanedResultPulledBO {

	private String channel;
	/**
	 * 借款流水号
	 */
	private String lendSerial;
	/**
	 * 渠道借款流水号
	 */
	private String channelLendSerial;
	
	/**
     * 渠道订单号
     */
    private String channelLoanId;
	/**
	 * 渠道个性化字段
	 */
	private Map<String,Object> extendInfo;
}
