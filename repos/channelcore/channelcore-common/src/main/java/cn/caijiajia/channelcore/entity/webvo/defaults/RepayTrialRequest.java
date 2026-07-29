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
public class RepayTrialRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 4207302098536794721L;

	@NotBlank
    private String userId;

    @NotBlank
    private String thirdOrderNo;

    private String periodNos;

    private String bankCardNo;

    /**
     * 授信流水号
     */
    private String applyNo;
}
