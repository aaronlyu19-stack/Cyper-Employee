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
public class CurrentBillRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 5343948126009563628L;

	@NotBlank
    private String userId;

    @NotBlank
    private String thirdOrderNo;
}
