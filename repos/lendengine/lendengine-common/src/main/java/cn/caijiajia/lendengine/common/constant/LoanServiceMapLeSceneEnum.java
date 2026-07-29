package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * 动态流程场景枚举
 */
@Getter
public enum LoanServiceMapLeSceneEnum {
	//试算枚举
	HEAVY_TRIAL("TRIAL", "试算页"),
	HEAVY_DATA_ASSEMBLE("DATA_ASSEMBLE", "组装数据获取真实利率"),

	DCP_DATA_ASSEMBLE("DCP_DATA_ASSEMBLE", "DCP组装数据获取真实利率"),
	HEAVY_RESELECT("RESELECT", "轮询放款获取真实利率"),
	HEAVY_FUND_TRIAL("FUND", "放款获取分期计划"),
	HEAVY_IN_COME("INCOME", "入账"),

	//路由枚举
	HEAVY_LEND_ROUTE_TRIAL("trial", "路由-试算环节"),
	HEAVY_LEND_ROUTE_ASYNC("async", "路由-异步路由"),
	HEAVY_LEND_ROUTE_REBUILD("rebuild", "路由-重建订单"),
	HEAVY_LEND_ROUTE_RESELECT("reselect", "路由-重路由"),


	//dcpSelectType
	DCP_SELECT_BANK_NORMAL("normal", "DCP正常选择资方"),
	DCP_SELECT_BANK_RESELECT("reselect", "DCP重新选择资方"),

	// bizStatus
	SUCCESS("SUCCESS", "成功"),
	FAILED("FAILED", "失败"),
	PROCESSING("PROCESSING", "处理中"),

	// 锁额/取消锁额场景
	REBUILD_SCENE("rebuild", "订单重建"),
	REDUCE_LEND_SCENE("reduceLend", "降额通过借款"),
	DEFAULT_SCENE("lend", "借款"),

	// 风控拒绝场景
	REDUCE_LEND_ACCOUNT_CHECK_REJECT("reduceAccountCheck", "降额借款account校验拒绝"),
	REDUCE_LEND_PLAN_CHECK_REJECT("reducePlanCheck", "降额借款借款方案校验拒绝"),
	RISK_REJECT("risk", "风控拒绝"),

	// 借款方案校验枚举
	LEND_SOLUTION_CHECK_REDUCE("checkReduce", "借款方案-降额校验"),

	// 借款提交校验枚举
	LEND_SUBMIT_CHECK_PRE_CARD("preCard", "借款提交校验-预绑卡"),
	LEND_SUBMIT_CHECK_ACCOUNT("account", "借款提交校验-账户校验"),
	LEND_SUBMIT_CHECK_LIMIT("limit", "借款提交校验-额度校验"),
	LEND_SUBMIT_CHECK_STAGE("stage", "借款提交校验-分期校验"),
	LEND_SUBMIT_CHECK_COUPON("coupon", "借款提交校验-优惠券校验"),
	LEND_SUBMIT_CHECK_FUND_CONFIG("fundConfig", "借款提交校验-资金配置中心校验"),
	LEND_SUBMIT_CHECK_PRODUCT_CONFIG("productConfig", "借款提交校验-产品工厂校验"),
	LEND_SUBMIT_CHECK_PASS("pass", "借款提交校验-校验通过"),

	// 后置补件阻断枚举
	LEND_SUBMIT_BLOCK_RISK("risk", "后置补件阻断-风险"),
	LEND_SUBMIT_BLOCK_PRODUCT("product", "后置补件阻断-产品"),
	LEND_SUBMIT_BLOCK_FUND("fund", "后置补件阻断-资方"),
	LEND_SUBMIT_BLOCK_MERGE("merge", "后置补件阻断-汇总"),

	;


	private String code;
	private String desc;

	LoanServiceMapLeSceneEnum(String code, String desc) {
		this.code = code;
		this.desc = desc;
	}
}
