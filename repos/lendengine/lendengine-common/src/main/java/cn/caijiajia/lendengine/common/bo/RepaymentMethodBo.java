package cn.caijiajia.lendengine.common.bo;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RepaymentMethodBo {
	/*
	 * 还款方式编码
	 */
	private String repaymentMethodCode;

	/**
	 * 还款方式名称
	 */
	private String repaymentMethodName;

	/**
	 * productCd
	 */
	private String productCd;

	/**
	 * 优先级
	 */
	private Integer priority;

	/**
	 * 还款方式的角标
	 */
	private String cornerMark;

	/**
	 * 还款方式的备注
	 */
	private String remark;


	/**
	 * 推荐的期数列表
	 */
	private List<PeriodBo> recommendedPeriodList;

	/**
	 * 可选的期数列表
	 */
	private List<PeriodBo> optionalPeriodList;
}
