package cn.caijiajia.channelcore.difference.zhx.entity.webvo.repay;

import javax.validation.constraints.NotBlank;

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
public class ZhxRepayTrialRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;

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
