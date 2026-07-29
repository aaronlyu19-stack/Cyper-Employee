package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongLendSubmitResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 4968754042242660975L;
	/**沃支付借款订单编号**/
	private String loanNo ;
	/**合作方借款订单编号**/
	private String hzfLoanNo ;
	/**资金方编码**/
	@Builder.Default
	private String fundCode = "35";
	/**放款状态**/
	private String status ;
	/**放款成功/失败时间**/
	private String loanTime ;
	/**结果描述**/
	private String resultMsg ;
	/**错误编码(线下约定)**/
	private String resultCode ;
	/**实际资金方中文名称**/
	private String realFundName ;
	/**一键用信标识**/
	private String quickLoadFlag ;
}
