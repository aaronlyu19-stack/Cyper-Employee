package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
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
public class LiantongLendQueryRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 361670254992740497L;
	/**沃支付借款订单编号**/
	private String loanNo ;
}
