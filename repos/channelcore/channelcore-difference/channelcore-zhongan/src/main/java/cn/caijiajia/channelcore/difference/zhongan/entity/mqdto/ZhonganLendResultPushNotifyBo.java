package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
@Builder
public class ZhonganLendResultPushNotifyBo extends RestFulRequestBody{
	private static final long serialVersionUID = -3885356106863775065L;


	/** 产品编码 **/
	private String productCode;

	/** 第三方用户号 **/
	private String thirdUserNo;

	/** 外部借款订单编号 **/
	private String loanApplyNo;

	/** 供应商借款协议号 **/
	private String loanContractNo;

	/** 放款状态
	 *
	 * 0	初始化
	 * 1	处理中
	 * 2	失败
	 * 3	成功
	 * 4	支用中
	 * 5	已支用
	 * 6	已撤销
	 * 7	失效
	 * 8	待验证
	 * **/
	private String status;

	/** 借款金额 **/
	private BigDecimal loanAmount;

	/** 放款金额, **/
	private BigDecimal withdrawAmount;

	/** 借款时间  yyyy-MM-dd HH:mm:ss**/
	private String loanDate;

	/** 放款银行卡号 **/
	private String withdrawCardNo;

	/** 放款时间,放款成功必传 **/
	private String withdrawDate;

	/** 借款期数 **/
	private Integer totalInstallmentNo;

	/** 还款方式
	 * 10	等额本金
	 * 20	等额本息
	 * 30	先息后本
	 * 40	等本等息
	 *
	 * **/
	private String repayWay;

	/** 订单类型
	 * 2=现金分期
	 * **/
	private String loanType;

	/** 资金方编码 **/
	private String fundCode;

	/** 资金方名称 **/
	private String fundName;

	/** 分期利率 **/
	private BigDecimal interestRate;

	/** 利率类型
	 * 1	年利率
	 * 2	季利率
	 * 3	月利率
	 * 4	周利率
	 * 5	日利率
	 * 6	期利率
	 *
	 * **/
	private String interestType;

	/** 保费费率 **/
	private BigDecimal policyRate;

	/** 保费费率类型
	 * 1	年费率
	 * 2	固定费率
	 * 3	月费率
	 * 4	周费率
	 * 5	日费率
	 * 6	期费率
	 * 7	季费率
	 *
	 * **/
	private String policyRateType;

	/** 保险类型 **/
	private String insuranceType;

	/** 待验证列表 **/
	private String verifyList;

	/** 结果码 **/
	private String resultCode;

	/** 结果描述 **/
	private String resultMsg;

	/** 用户文档 **/
	private UserProfile userProfile;


	public static final class UserProfile{

		/** 标签
		 * 1-首贷
		 * 2-复贷
		 * 3-未结清用户加贷
		 * **/
		private Integer userLoanStateTag;
	}
}
