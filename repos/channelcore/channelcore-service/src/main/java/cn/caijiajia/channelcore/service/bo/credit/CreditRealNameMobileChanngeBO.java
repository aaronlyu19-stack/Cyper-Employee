package cn.caijiajia.channelcore.service.bo.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class CreditRealNameMobileChanngeBO extends AbstractSerializable{
	private static final long serialVersionUID = -5303122449450645913L;
	/** 实名手机号变更结果 **/
	private RealNameMbileChanngeResultEnum result;
	/** 失败原因 **/
	private String message;
	/** 构建审核对象（可能为空） **/
	private CreditApplyRequest buildCreditApplyRequest;
	
	public static enum RealNameMbileChanngeResultEnum {
		AUDIT, //修改中
		SUCCESS, //修改成功
		NO_NEED,//无需修改
		UNKNOWN,//未知
		FAIL //修改失败
	}
}
