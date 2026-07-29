package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendSubmitResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 2968754042242660975L;
	/**贷款ID**/
	private String loanOrderId ;
	/**
	 * 借款状态
	 * 1: 放款成功
	 * 2: 放款失败
	 * 3: 处理中**/
	private int status ;
	/**code码**/
	private String code ;
	/**借款信息：包括失败原因**/
	private String message ;

	/** 计划列表（后面字段为该List中详细参数)，放款成功必填 */
	private List<DidiLendSubmitRequest.RepayPlan> repayPlanList;

}
