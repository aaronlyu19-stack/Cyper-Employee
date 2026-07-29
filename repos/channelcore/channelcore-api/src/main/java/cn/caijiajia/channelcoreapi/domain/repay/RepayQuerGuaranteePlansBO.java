package cn.caijiajia.channelcoreapi.domain.repay;

import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <strong>融担批量查询渠道分期计划</strong>
 *
 * @author: shaowei.duan
 * 
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayQuerGuaranteePlansBO {
	/**
	 * 借据号列表
	 */
	private List<Loan> loanList;
	
	@Getter
	@Setter
	@ToString
	@Accessors(chain = true)
	public static class Loan {
		/**
		 * 渠道借款流水号
		 */
		private String channelLoanId;
		/**
		 * 渠道订单号
		 */
		private String channelLendSerial;
		/**
		 * 渠道个性化字段
		 */
		private Map<String,Object> lendInfo;
	}
	
}
