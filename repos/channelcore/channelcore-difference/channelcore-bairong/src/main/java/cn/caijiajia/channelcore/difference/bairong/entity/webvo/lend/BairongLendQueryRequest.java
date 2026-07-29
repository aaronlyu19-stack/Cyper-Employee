package cn.caijiajia.channelcore.difference.bairong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongLendQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -3074776605426026563L;
	/** 平台借款流水号 **/
	@NotNull(message = "‘平台借款流水号’参数不能为空")
	private Integer loanId;
	
}
