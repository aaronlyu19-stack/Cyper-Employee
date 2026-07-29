package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ZhxRepayQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;

	private String userId;

    private String repaymentId;

}
