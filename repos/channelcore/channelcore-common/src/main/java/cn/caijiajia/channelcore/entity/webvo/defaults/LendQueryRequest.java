package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -5089165539352483485L;

    private String userId;

    private String thirdOrderNo;

    /**
     * 授信流水号
     */
    private String applyNo;

    /**
     * 渠道权益流水号
     */
    private String channelEquityOrderNo;
}
