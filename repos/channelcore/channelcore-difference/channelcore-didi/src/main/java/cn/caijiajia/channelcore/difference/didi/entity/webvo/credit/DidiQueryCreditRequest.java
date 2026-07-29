package cn.caijiajia.channelcore.difference.didi.entity.webvo.credit;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiQueryCreditRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -699936097872645414L;
    @NotNull(message = "授信风控申请ID不能为空")
    private String applicationId;
}
