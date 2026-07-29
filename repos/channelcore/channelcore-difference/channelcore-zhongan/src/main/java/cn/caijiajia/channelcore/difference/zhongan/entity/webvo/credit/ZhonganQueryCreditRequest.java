package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.credit;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ZhonganQueryCreditRequest extends ZhonganRequestBody {
	private static final long serialVersionUID = -399936097872645414L;
	@NotBlank(message = "授信申请号")
    private String outerCreditApplyNo;
}
