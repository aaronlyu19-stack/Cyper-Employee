package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants;

import lombok.Getter;

/**
 * @author limingliang
 */
public enum LeLogMonitorKey {

    /**
     * leLogMonitorKey
     */
    BIZ_FLOW_MODULE_EXCEPTION("lendengine_lendapply_bizflow_exception", "bizFlow流程节点异常"),
    BIZ_FLOW_TIMEOUT("lendengine_lendapply_bf_module_timeout", "bizFlow流程节点执行超时"),
    BIZ_FLOW_DATA_CHECK_BLOCKED("lendengine_lendapply_bf_datacheck_blocked", "bizFlow参数校验节点拦截"),
    ENTRANCE_EXCEPTION("lendengine_lendapply_entrance_exception", "流程入口处理异常"),

    /**
     * 借款路由 4.0
     */
    RISK_BLOCK("lendengine_risk_block", "风险/资方阻断及补件"),
    LEND_ROUTE_V4_CACHE("lendengine_lend_route_v4_cache", "丘比特路由v4缓存"),
    CUSTOMER_STRATEGY("lendengine_customer_strategy", "客群策略"),
    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    LeLogMonitorKey(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
