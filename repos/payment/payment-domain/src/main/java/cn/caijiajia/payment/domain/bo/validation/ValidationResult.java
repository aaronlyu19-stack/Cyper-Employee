package cn.caijiajia.payment.domain.bo.validation;

import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import cn.caijiajia.payment.domain.dto.SingContractProtocolInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValidationResult implements IBaseResult {

	private ValidationResultEnum status;

	/**
	 * 渠道方返回的code，只支持数字类型（渠道返回码不是int时为空）
	 */
	private Integer code;

	/**
	 * 渠道方返回的code,支持字符类型，功能同code
	 */
	private String retCode;

	/**
	 * 转换后payment自身code
	 */
	private Integer hbCode;

	/**
	 * 渠道方返回原始message
	 */
	private String thirdPartyMessage;

	/**
	 * 内部结果码列表
	 */
	private List<String> innerResultCodeList = Collections.emptyList();

	/**
	 * 验证描述（渠道方、还呗）
	 */
	private String message;

	/**
	 * 渠道方返回报文
	 */
	private String thirdPartyResult;

	/**
	 * 渠道方的状态码/结果码
	 */
	private String statusOriginal;

	/**
	 * 验卡交易流水号（上游系统透传的业务流水号）
	 * 此字段有改动需要和上游确认，是否每次验卡都会透传过来
	 */
	private String transSerialNo;

	/**
	 * 协议验卡协议号
	 */
	private String contractNo;

	/**
	 * 商户号
	 */
	private String merchId;

	/**
	 * 第三方交易流水号（渠道方返回的流水号）
	 * 在连连渠道中此字段用与表示渠道方用户id(user_id)
	 */
	private String thirdPartySerial;

	/**
	 * 扩展信息
	 */
	private String rsv;

	/**
	 * 支付渠道返回的银联挂载协议信息
	 */
	private List<SingContractProtocolInfo> singContractProtocolInfoList;

}
