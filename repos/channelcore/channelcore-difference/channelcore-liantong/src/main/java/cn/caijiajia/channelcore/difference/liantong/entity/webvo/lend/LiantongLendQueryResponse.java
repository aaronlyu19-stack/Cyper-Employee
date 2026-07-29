package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongLendQueryResponse extends RestFulResponseBody {
	private static final long serialVersionUID = 4858267510443962557L;
	/** 沃支付借款订单编号 **/
	private String loanNo;
	/** 合作方借款订单编号 **/
	private String hzfLoanNo;
	/** 借款状态 **/
	@Builder.Default
	private String status = "S";
	/** 结果描述 **/
	private String resultMsg;
	/** 错误编码(线下约定) **/
	private String resultCode;
	/** 放款成功/失败时间  **/
	private String loanTime;
	/** 放款金额  **/
	private String withdrawAmount;
	/** 放款银行卡号  **/
	private String withdrawCardNo;
	/** 期数  **/
	private String totalInstallmentNo;
	/** 还款方式  **/
	@Builder.Default
	private String repayWay = "20";
	/** 资金方编码  **/
	@Builder.Default
	private String fundCode = "35";
	/** 分期利率  **/
	private String interestRate;
	/** 利率类型  **/
	@Builder.Default
	private String interestType = "1";
	/** 保费费率  **/
	private String policyRate;
	/** 保费类型  **/
	@Builder.Default
	private String policyRateType = "1";
	/** 借据类型，区分首借/复借  **/
	private String loanType;
	/** 实际资金方中文名称  **/
	private String realFundName;
	/** 一键用信标识  **/
	private String quickLoadFlag;
}
