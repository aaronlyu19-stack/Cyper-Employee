package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongLendQueryResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 4792218352603065754L;
	/** 业务状态码(
	 *      7001-放款成功
			7002-放款中
			7003-放款失败(可重试，会使用新的loanId流水号)
			7004-放款失败（可重试，会使用旧的loanId流水号）
			7008-额度取消，订单结束，用户需重新通过”进件推送”接口发起授信申请
			) **/
	@Builder.Default
	private Integer status = 7001;
	/** 描述 **/
	private String remark;
	/** 放款金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer loanAmount;
	/** 应还金额 **/
	@JSONField(serializeUsing = MoneyParser.class)
	private Integer repayAmount;
	/** 放款时间（毫秒时间戳） **/
	private Long loanDate;
	/** 放款年利率  **/
	private String yearRate;
	/**
	 * 资金提供方名称
	 */
	private String fundName;
	/**
	 * 资金提供方说明
	 */
	private String fundDesc;
}
