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
public class RepayQueryRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 3026489150918973269L;

	@NotBlank
    private String userId;

    @NotBlank
    private String repaymentId;

    /**
     * 授信流水号
     */
    private String applyNo;
}
