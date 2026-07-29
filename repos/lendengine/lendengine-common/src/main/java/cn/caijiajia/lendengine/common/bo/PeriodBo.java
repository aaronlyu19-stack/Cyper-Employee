package cn.caijiajia.lendengine.common.bo;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PeriodBo {
	/**
	 * 期数编码
	 */
	private Integer periodCode;
	/**
	 * 期数名称
	 */
	private String periodName;
	/**
	 * 0-可选 1-推荐
	 */
	private Integer pattern;

	/**
	 * 推荐方式
	 */
	private String preferredMethod;
	/**
	 * 角标
	 */
	private String cornerMark;
	/**
	 * 推荐语
	 */
	private String recommendRemark;
	/**
	 * 借款金额上限
	 */
	private Integer loanAmountLimitMax;
	/**
	 * 借款金额下限
	 */
	private Integer loanAmountLimitMin;
	/**
	 * 优先级
	 */
	private Integer priority;

}
