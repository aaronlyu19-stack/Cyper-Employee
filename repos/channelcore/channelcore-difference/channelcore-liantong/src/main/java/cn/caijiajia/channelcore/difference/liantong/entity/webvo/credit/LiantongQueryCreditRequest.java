package cn.caijiajia.channelcore.difference.liantong.entity.webvo.credit;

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
public class LiantongQueryCreditRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -856936097872645414L;
    @NotBlank(message = "授信流水号不能为空")
    private String creditNo;
}
