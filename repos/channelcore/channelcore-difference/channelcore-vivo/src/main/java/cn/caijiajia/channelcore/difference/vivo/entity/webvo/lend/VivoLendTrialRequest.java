package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class VivoLendTrialRequest extends RestFulRequestBody{
	private static final long serialVersionUID = -3997725318749037108L;
	/** 用户ID **/
	@NotBlank(message = "用户ID必填")
	private String openId;
	/** 用户授信申请案件编号 **/
	@NotBlank(message = "用户授信申请案件编号必填")
	private String creditRefNo;
	/** 借款金额 **/
	@JSONField(deserializeUsing = MoneyParser.class)
	@NotNull(message = "借款金额必填")
	private Integer transAmt;
	/** 分期数 **/
	@NotNull(message = "分期数必填")
	private Integer installTotalCnt;
	/** 还款方式 **/
	@NotBlank(message = "还款方式必填")
	private String repaymentMethod;
	/** 优惠券编码 **/
	private String couponNo;
}
