package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;


@Getter
public enum BizFlowNodeEnum {

	H_CUSTOMER_STRATEGY(BizFlowConstants.H_CUSTOMER_STRATEGY, "重资产客群策略"),
	H_FRONT_CUSTOMER_STRATEGY(BizFlowConstants.H_FRONT_CUSTOMER_STRATEGY, "重资产客群策略前置"),
	H_FUND_CONFIG(BizFlowConstants.H_FUND_CONFIG, "资金配置"),
	H_FUND_SORT(BizFlowConstants.H_FUND_SORT, "资金排序"),
	H_TC_FILTER_FUND(BizFlowConstants.H_TC_FILTER_FUND, "头寸过滤"),
	H_NARROW_FUND(BizFlowConstants.H_NARROW_FUND, "锁定范围"),
	H_ADMISSION(BizFlowConstants.H_ADMISSION, "准入子流程"),
	H_BU_SORT(BizFlowConstants.H_BU_SORT, "bu排序结果处理"),
	H_FINAL_SORT(BizFlowConstants.H_FINAL_SORT, "最终排序"),
	H_ASSEMBLY(BizFlowConstants.H_ASSEMBLY, "数据装配"),
	H_FRONT_ASSEMBLY(BizFlowConstants.H_FRONT_ASSEMBLY, "资金数据装配"),
	H_BU_STRATEGY(BizFlowConstants.H_BU_STRATEGY, "bu策略key获取"),
	H_DOWN_GRADE_LOGIC(BizFlowConstants.H_DOWN_GRADE_LOGIC, "客群降级逻辑"),
	H_CUSTOMER_PARSE(BizFlowConstants.H_CUSTOMER_PARSE, "解析客群策略"),
	H_FRONT_ADMISSION(BizFlowConstants.H_FRONT_ADMISSION, "准入前置"),
	H_FRONT_DOWN_GRADE_LOGIC(BizFlowConstants.H_FRONT_DOWN_GRADE_LOGIC, "降级前置"),
	H_FUND_ASSEMBLY(BizFlowConstants.H_FUND_ASSEMBLY, "资方数据装配"),
	H_POST_FINAL_SORT(BizFlowConstants.H_POST_FINAL_SORT, "最终排序后置"),

	L_SYNC_LIGHT_AVAILABLE_LIMIT(BizFlowConstants.L_SYNC_LIGHT_AVAILABLE_LIMIT, "同步轻资产额度"),
	L_LIGHT_LEND_ROUTE_STRATEGY_BOTTOM(BizFlowConstants.L_LIGHT_LEND_ROUTE_STRATEGY_BOTTOM, "策略兜底"),
	L_CUSTOMER_STRATEGY(BizFlowConstants.L_CUSTOMER_STRATEGY, "轻资产客群策略"),
	L_FUND_CONFIG(BizFlowConstants.L_FUND_CONFIG, "轻资产资金配置"),
	L_ASSEMBLY(BizFlowConstants.L_ASSEMBLY, "轻资产数据装配"),
	;

	private String beanCode;
	private String nodeDesc;

	BizFlowNodeEnum(String beanCode, String nodeDesc) {
		this.beanCode = beanCode;
		this.nodeDesc = nodeDesc;

	}


}
