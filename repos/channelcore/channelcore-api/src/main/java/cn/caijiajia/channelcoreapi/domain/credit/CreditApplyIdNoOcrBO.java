package cn.caijiajia.channelcoreapi.domain.credit;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class CreditApplyIdNoOcrBO {

	/**
	 * ocr解析状态
	 */
	private CreditApplyIdNoOcrStatus collectStatus;
	/**
	 * 失败描述
	 */
	private String msg ;
	/**
	 * ocr执行次数
	 */
	private Integer idNoOcrParseRunNum = 0;
	
	public static enum CreditApplyIdNoOcrStatus{
		SUCCESS, //成功
		FAIL, //失败（可重试）
		PARAM_INVALID //无效（不可重试）
	}
}
