package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendResultPush extends RestFulRequestBody {
	private static final long serialVersionUID = -7966176495267022704L;
	private String result;
    private String reasonCode;
    private String reasonMsg;
    private String userId;
    private String thirdOrderNo;
    private Long resultTime;
}
