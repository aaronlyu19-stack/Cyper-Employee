package cn.caijiajia.lendengine.lendapply.bizflow.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 */
public enum BizFlowFactEnum implements IElementProvided {

    /**
     * bizFlowFactEnum
     */
    FLOW_SELECTED("flowSelected", "已选择的业务流程"),
    ORDER_PERSISTENCE_SUCCESS("orderPersistenceSuccess", "订单持久化成功"),
    STAGE_ORDER_LOCK_SUCCESS("stageOrderLockSuccess", "借款订单预留成功"),
    LEND_RESOURCE_LOCK_SUCCESS("lendResourceLockSuccess", "借款资源预留成功"),
    LOAN_AUDIT_SUCCESS("loanAuditSuccess", "借款审核成功"),
    FLASH_PAY_SUCCESS("flashPaySuccess", "闪付交易成功"),
    SELECTED_BANK("selectedBank", "已选择的资方"),
    SELECT_BANK_SUCCESS("selectBankSuccess", "选择资方成功"),
    BANK_SELECTED_VALID("bankSelectedValid", "已选择的资方是否有效"),
    //    DOCKING_AUDIT_SUCCESS("dockingAuditSuccess", "资方审核成功"),
    //    PUSH_HOLD_ENABLED("pushHoldEnabled", "hold帐生效"),
    DOCKING_LOAN_SUCCESS("dockingLendProcessSuccess", "资方放款成功"),
    DOCKING_LOAN_CALL_SUCCESS("dockingLendCallSuccess", "资方放款调用成功"),
    RESELECT_BANK_SUCCESS("reselectBankSuccess", "重选择资方成功"),
    LEND_HOLD_ENABLED("lendHoldEnabled", "借款hold启用"),
    REBUILD_APPLY_BIZ_SERIAL("rebuildApplyBizSerial", "重建订单业务流水号"),
    MANUAL_REBUILD_ORDER_DANGEROUS("manualRebuildOrderDangerous", "「高危」手动重建订单"),
    DOCKING_LEND_FAILED_AUDIT_RESULT("dockingLendFailedAuditResult", "资方放款失败后风控结果"),

    DCP_RESELECT_BANK_INFO("dcpReselectBankInfo", "闪付重新获取资方路由"),

    /**
     * decision
     */
    DECISION_DOCKING_DO_LEND("decisionDoLend", "决策-资方放款"),
    DECISION_DOCKING_DO_LEND_REASON("decisionDoLendReason", "决策-资方放款失败原因"),
    DECISION_DOCKING_LEND_FAILED_PROCEED("decisionDockingLendFailedProceed", "决策-资方放款失败后"),


    REBUILD_ORDER("rebuildOrder", "重建订单流程"),
    REBUILD_ORDER_PERSISTENCE_SUCCESS("rebuildOrderPersistenceSuccess", "重建订单持久化成功"),
    AMOUNT_LIMIT_CHECK_SUCCESS("amountLimitCheckSuccess", "额度校验成功"),
    PRE_LIGHT_LOAN("preLightLoan", "轻资产预借款"),
    PRE_LIGHT_CREDIT_AUDIT_RESULT("preLightCreditAuditResult", "轻资产预借款授信结果成功"),

    //重资产导轻
    HEAVY_TO_LIGHT_CHECK_SUCCESS("heavyToLightCheckSuccess", "重资产导轻额度校验成功"),
    HEAVY_TO_LIGHT_RATE_CHECK_SUCCESS("heavyToLightRateCheckSuccess", "重资产导轻利率校验成功"),
    HEAVY_TO_LIGHT_STAGE_CHECK_SUCCESS("heavyToLightStageCheckSuccess", "重资产导轻分期校验成功"),

    HEAVY_TO_LIGHT_REJECT("heavyToLightReject", "重资产导轻风控拒绝流程"),
    IS_HEAVY_TO_LIGHT("isHeavyToLight", "重转轻流程赋值，轻资产轮询使用"),
    HEAVY_TO_LIGHT_F_REASON("heavyToLightFailReason", "重转轻流程赋值，原重资产订单失败原因"),
    HEAVY_TO_LIGHT_H_RATE("heavyToLightRate", "重转轻流程赋值，原重资产订单券后利率"),

    // 断直连
    LOAN_AUDIT_INNER_SUCCESS("loanAuditInnerSuccess", "数禾风控审核结果成功"),
    CUTLINE_LOAN_AUDIT_OVERTIME("cutlineLoanAuditOvertime", "断直连风控审核超时"),
    CUTLINE_LOAN_AUDIT_OVERTIME_PHASE("cutlineLoanAuditOvertimePhase", "断直连风控审核超时阶段"),
    CUT_LINE_MODE_AUDIT_INPUT_KEY("cutLineMode", "断直连模式风控审核"),

    // 回调消息信息key
    CALL_BACK_MSG("callBackMsg", "回调消息"),
    BIZ_FLOW_NODE_RETRY("bizFlowNodeRetry", "bizFlow节点重试"),
    BIZ_FLOW_15_FLAG("bizFlow15Flag", "bizFlow1.5流程标识"),

    // 协议生成
    PRODUCT_CONTRACT_CREATE_BLOCK("productContractCreateBlock", "协议生成阻塞"),
    PRODUCT_CONTRACT_CREATE_SUBMIT_FUSE("productContractCreateSubmitFuse", "协议生成阻塞"),

    // 轻资产轮询
    LIGHT_PRE_LOAN_RE_ROUTE("lightPreLoanReRoute", "轻资产轮询-轻资产预借款标识"),
    RESELECT_LIGHT_BANK_SUCCESS("reselectLightBankSuccess", "轻资产重选择资方成功"),
    LIGHT_ASSET_REBUILD_COUNT("lightAssetRebuildCount", "轻资产重选择资方次数"),
    LIGHT_POLLING_RESULT("lightPollingResult", "轻资产轮询子流程结果"),

    VARIABLE_INTEREST_RATE_WITH_NULL("variableInterestRateWithNull", "浮动利率获取为空"),

    // hold账置失败后轮询
    HOLD_DO_FAIL_POLLING("holdDoFailPolling", "hold账置失败后轮询结果"),

    // hold超时释放
    EQUITY_NOTICE_RESULT("equityNoticeInput", "权益通知结果"),
    HOLD_TIMEOUT_RELEASE("holdTimeoutRelease", "hold超时释放"),
    HAS_USED_EQUITY_RELEASE("hasUsedEquityRelease", "使用权益释放"),

    ;

    @Getter
    private final String key;

    @Getter
    private final String caption;

    BizFlowFactEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }
}
