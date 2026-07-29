package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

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
public class BairongLendSubmitResponse extends RestFulResponseBody {
	private static final long serialVersionUID = -1687710166511242261L;
	/** 业务状态码（4001-确认借款成功
			4002-确认借款失败（可重试，会使用旧的loanId流水号）
			4003-确认借款拒绝(可重试，会使用新的loanId流水号)
			） **/
	@Builder.Default
	private Integer status = 4001;
	/** 描述 **/
	private String remark;
}
