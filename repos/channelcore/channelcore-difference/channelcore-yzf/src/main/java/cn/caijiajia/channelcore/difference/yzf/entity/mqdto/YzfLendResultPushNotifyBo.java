package cn.caijiajia.channelcore.difference.yzf.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class YzfLendResultPushNotifyBo extends RestFulRequestBody{
	private static final long serialVersionUID = -7885356106863275065L;
	/** 放款订单号 **/
	private String requestSeq;
	/** 授信申请流水号 **/
	/** 翼支付内部申请流水号 **/
	private String applyNo;
	/** 放款状态 **/
	/** SUCCESS:成功,
			APPLYING:处理中,
			FAIL:失败
    **/
	private String grantResult;
	/** 借款金额 **/
	/// 单位（元）
	private String lendingAmount;
	/** 放款金额 **/
	/// 结果为SUCCESS时必填
	private String withdrawAmount;
	/** 放款失败原因 **/
	//// 结果为FAIL时必填
	private String failReason;
	/** 放款失败编码 **/
    /// 结果为FAIL时必填
	private String failCode;
	/** 资金方编码 **/
	/// 结果为SUCCESS时必填
	private String fundCode;
	/** 资金方名称 **/
	/// 结果为SUCCESS时必填
	private String fundName;
	/** 利率类型 **/
	/** 日利率/ DAY_RATE；
			月利率/MONTH_RATE；
			年利率/ YEAR_RATE
			**/
	private String interestType;
	/** 利率 **/
	private String interestRate;
	/** 保费费率 **/
	private String policyRate;
	/** 保费费率类型 **/
	/** 日利率/ DAY_RATE；
		月利率/MONTH_RATE；
		年利率/ YEAR_RATE
		**/
	private String policyRateType;
	/** 保险类型 **/
	/** 1=信用险
				2=保证险
				**/
	private String insuranceType;
	/** 放款完成时间 **/
	//// yyyy-MM-dd HH:mm:ss
	private String lendingFinishDate;
	/** 合作方订单号 **/
	private String outerOrderNo;
	/** 保单号 **/
	private String insuranceNo;
	/** 合同号 **/
	private String contractNo;
}
