package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
public class ZhonganLendQueryRequest extends ZhonganRequestBody {
	private static final long serialVersionUID = 3858449977570125116L;
	/** 外部借款订单编号 **/
	@NotBlank(message="外部借款订单编号必填")
	private String loanOuterNo;
	/** 授信申请号 **/
	@NotBlank(message="授信申请号必填")
	private String outerCreditApplyNo;
}
