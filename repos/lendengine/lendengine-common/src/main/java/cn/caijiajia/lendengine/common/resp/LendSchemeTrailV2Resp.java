package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendSchemeTrailV2Resp extends LendengineBaseResp {
	/**
	 * 还款计划列表
	 */
	private List<RepayPlanBo> repayPlans;
	/**
	 * 总还款金额（含手续费）
	 */
	private Integer totalRepayAmount;
	/**
	 * 总借款金额
	 */
	private Integer totalLendAmount;
	/**
	 * 总保费
	 */
	private Integer totalWarrantyFee;
	/**
	 * 总手续费
	 */
	private Integer totalFee;
	/**
	 * 费率
	 */
	private String feeRate;
	/**
	 * 费率类型
	 */
	private String feeType;
	/**
	 * 客户层年化费率「仅重资产会返回该值」
	 */
	private BigDecimal customerIRR;
	/**
	 * 实际试算的年化费率「仅重资产会返回该值」
	 */
	private BigDecimal lendRateIRR;
	/**
	 * 费率描述，某些轻资产方会返回此信息
	 */
	private String feeRateDsp;
	/**
	 * 费率区间(主要用于TT_NO_CREDIT)
	 */
	private String minFeeRate;
	private String maxFeeRate;

	/**
	 * 总手续费区间(主要用于TT_NO_CREDIT)
	 */
	private Integer minTotalFee;
	private Integer maxTotalFee;
	/**
	 * 名义综合年化成本
	 */
	private BigDecimal nameAnnualFeeRate;
	/**
	 * 实际综合年化成本
	 */
	private BigDecimal realAnnualFeeRate;
}
