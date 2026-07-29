package cn.caijiajia.lendengine.lendapply.bizflow.constants;

import cn.caijiajia.lendengine.lendapply.bizflow.definition.IBizFlowDeclaration;
import lombok.Getter;

/**
 * @author liMingLiang
 */
public enum BizFlowDeclarationEnum implements IBizFlowDeclaration {

    /**
     * bizFlowDeclarationEnum
     */
    DEFAULT("default", "缺省节点"),
    LEND_APPLY_PLACEHOLDER("lendApplyPlaceholder", "bizFlow流程节点占位符"),
    LEND_APPLY_PAUSED("lendApplyPaused", "bizFlow流程暂停节点(只在第一次进入时暂停)"),

    /**
     * ************************
     * API: /lend/apply/commit
     * KEY: LendEngine_LendApply_AssetAccess_Commit
     * ************************
     * <p>
     * 参数装配
     */
    LEND_APPLY_DATA_ASSEMBLE_DEFAULT("lendApplyDataAssemble", "参数装配「通用」"),
    LEND_APPLY_DATA_ASSEMBLE_HEAVY_ASSET("lendApplyDataAssembleHeavyAsset", "参数装配「重资产」"),
    LEND_APPLY_DATA_ASSEMBLE_FLASH_PAY("lendApplyDataAssembleFlashPay", "参数装配「闪付」"),
    LEND_APPLY_DATA_ASSEMBLE_ECOM_PAY("lendApplyDataAssembleEcomPay", "参数装配「电商」"),
    /**
     * 参数校验
     */
    LEND_APPLY_DATA_CHECK_DEFAULT("lendApplyDataCheck", "参数校验「通用」"),
    LEND_APPLY_DATA_CHECK_HEAVY_ASSET("lendApplyDataCheckHeavyAsset", "参数校验「重资产」"),
    LEND_APPLY_DATA_CHECK_FLASH_PAY("lendApplyDataCheckFlashPay", "参数校验「闪付」"),
    LEND_APPLY_DATA_CHECK_ECOM_PAY("lendApplyDataCheckEcomPay", "参数校验「电商」"),
    /**
     * 借款订单Try
     */
    LEND_APPLY_STAGE_ORDER_TRY_FLASH_PAY("lendApplyStageOrderTryFlashPay", "借款订单Try「闪付」"),
    LEND_APPLY_STAGE_ORDER_TRY_ECOM_PAY("lendApplyStageOrderTryEcomPay", "借款订单Try「电商」"),
    LEND_APPLY_STAGE_ORDER_TRY_HEAVY_ASSET("lendApplyStageOrderTryHeavyAsset", "借款订单Try「重资产」"),

    /**
     * 路由资方
     */
    LEND_APPLY_SELECT_BANK_ECOM_PAY("lendApplySelectBankEcomPay", "路由资方「电商」"),
    LEND_APPLY_SELECT_BANK_FLASH_PAY("lendApplySelectBankFlashPay", "路由资方「闪付」"),
    LEND_APPLY_SELECT_BANK_HEAVY_ASSET("lendApplySelectBankHeavyAsset", "路由资方「重资产」"),
    LEND_APPLY_SELECT_BANK_HEAVY_ASSET_REBUILD_ORDER("lendApplySelectBankHeavyAssetRebuildOrder", "路由资方「重资产重建订单」"),
    LEND_APPLY_SELECT_BANK_FUND_TAG_PREVIOUS("lendApplySelectBankFundTagPrevious", "路由资方资金打标前序处理"),
    LEND_APPLY_SELECT_BANK_FUND_TAG_PERSISTENCE("lendApplySelectBankFundTagPersistence", "路由资方资金打标持久化"),
    /**
     * 信贷协议创建
     */
    LEND_APPLY_AGREEMENT_CREATION_PREPARE("lendApplyAgreementCreationPrepare", "协议创建准备"),
    LEND_APPLY_AGREEMENT_CREATION_SUBMIT("lendApplyAgreementCreationSubmit", "协议创建提交"),
    LEND_APPLY_PRODUCT_CREDIT_CONTRACT_CREATION("lendApplyProductCreditContractCreation", "产品授信协议创建"),
    LEND_APPLY_PRODUCT_CREDIT_CONTRACT_RESULT("lendApplyProductCreditContractResult", "产品授信协议结果处理"),

    LEND_APPLY_STAGE_ORDER_TRY_PROCEED("lendApplyStageOrderTryProceed", "创建订单后续处理"),
    LEND_APPLY_RECORD_PERSISTENCE("lendApplyRecordPersistence", "借款记录持久化"),
    LEND_APPLY_REBUILD_RECORD_PERSISTENCE("lendApplyRebuildRecordPersistence", "重建订单借款记录持久化"),
    LEND_APPLY_STAGE_ORDER_TRY_PREVIOUS("lendApplyStageOrderTryPrevious", "创建订单前序处理"),
    LEND_APPLY_LEND_RESOURCE_TRY("lendApplyLendResourceTry", "借款资源Try"),

    /**
     * 借款权益
     */
    LEND_APPLY_LEND_EQUITY_HOLD("lendApplyLendEquityHold", "借款权益hold"),
    LEND_APPLY_LEND_EQUITY_CALL_HOLD("lendApplyLendEquityCallHold", "借款权益hold(召回)"),
    LEND_APPLY_LEND_EQUITY_HOLD_RELEASE("lendApplyLendEquityHoldRelease", "借款权益hold释放"),
    LEND_APPLY_LEND_EQUITY_ASSEMBLE("lendApplyLendEquityAssemble", "借款权益组装"),
    LEND_APPLY_LEND_EQUITY_CREATE("lendApplyLendEquityCreate", "借款权益创建"),
    LEND_APPLY_LEND_EQUITY_CANCEL("lendApplyLendEquityCancel", "借款权益取消"),

    LEND_APPLY_LEND_AUDIT_SUBMIT("lendApplyLendAuditSubmit", "风控审核提交"),
    LEND_APPLY_LEND_AUDIT_RESULT("lendApplyLendAuditResult", "风控结果回调及查询"),

    /**
     * 断直连相关节点
     */
    LEND_APPLY_CUT_LINE_MODE("lendApplyCutLineMode", "断直连模式获取"),
    LEND_APPLY_LEND_AUDIT_INNER_SUBMIT("lendApplyLendAuditInnerSubmit", "断直连内部风控审核提交"),
    LEND_APPLY_LEND_AUDIT_INNER_RESULT("lendApplyLendAuditInnerResult", "断直连内部风控审核结果回调及查询"),
    LEND_APPLY_LEND_AUDIT_THIRD_PARTY_SUBMIT("lendApplyLendAuditThirdPartySubmit", "断直连外部风控审核提交"),
    LEND_APPLY_LEND_AUDIT_THIRD_PARTY_RESULT("lendApplyLendAuditThirdPartyResult", "断直连外部风控审核结果回调及查询"),
    LEND_APPLY_LEND_AUDIT_OVERTIME("lendApplyLendAuditOvertime", "风控审核超时处理"),


    /**
     * ************************
     * DCP
     * ************************
     */
    LEND_APPLY_DCP_FLOW_SELECT("lendApplyDcpFlowSelected", "还享花流程选择"),

    LEND_APPLY_FLASH_PAY_LEND_AUDIT_RESULT("lendApplyFlashPayLendAuditResult", "风控结果处理「闪付」"),
    LEND_APPLY_FLASH_PAY_TRADE_RESULT_CALLBACK("lendApplyFlashPayTradeResultCallback", "闪付结果回调"),
    LEND_APPLY_FLASH_PAY_TRADE_RESULT_DEAL("lendApplyFlashPayTradeResultDeal", "闪付结果处理"),
    LEND_APPLY_FLASH_PAY_INITIAL_SELECT_BANK_PERSISTENCE("lendApplyFlashPayInitialSelectBankPersistence", "闪付资方首次路由结果持久化"),

    LEND_APPLY_RESELECT_BANK_PREPARE("lendApplyReselectBankPrepare", "资方重路由准备"),

    /**
     * 银企直联打款
     */
    LEND_APPLY_DCP_CMBC_MERCH_PAY_PREPARE("lendApplyDcpCmbcMerchPayPrepare", "DCP银企直联打款准备"),
    LEND_APPLY_DCP_CMBC_MERCH_PAY_SUBMIT("lendApplyDcpCmbcMerchPaySubmit", "DCP银企直联打款提交"),
    /**
     * ************************
     * API: /lend/apply/resume
     * KEY: LendEngine_LendApply_AssetAccess_Resume
     * ************************
     * 决策
     */
    LEND_APPLY_DECISION_INPUT("lendApplyDecisionInput", "决策输入项"),
    LEND_APPLY_DECISION_DO_LEND_PREVIOUS("lendApplyDecisionDoLendPrevious", "决策-放款执行-准备"),
    LEND_APPLY_DECISION_DO_LEND_PROCEED("lendApplyDecisionDoLendProceed", "决策-放款执行-结果处理"),
    LEND_APPLY_DECISION_DO_LEND_PREVIOUS_FLASH_PAY("lendApplyDecisionDoLendPreviousFlashPay", "决策-放款执行-准备「闪付」"),
    LEND_APPLY_DECISION_DO_LEND_PROCEED_FLASH_PAY("lendApplyDecisionDoLendProceedFlashPay", "决策-放款执行-结果处理「闪付」"),

    LEND_APPLY_DECISION_DO_LEND_PREVIOUS_LIGHT("lendApplyDecisionDoLendPreviousLight", "决策-放款执行-准备「轻资产」"),
    LEND_APPLY_DECISION_DO_LEND_PROCEED_LIGHT("lendApplyDecisionDoLendProceedLight", "决策-放款执行-结果处理「轻资产」"),

    LEND_APPLY_DECISION_AFTER_RESELECT_BANK_PREVIOUS("lendApplyDecisionAfterReselectBankPrevious", "决策-资方重路由后-准备"),
    LEND_APPLY_DECISION_AFTER_RESELECT_BANK_PROCEED("lendApplyDecisionAfterReselectBankProceed", "决策-资方重路由后-结果处理"),

    /**
     * 风控
     */
    LEND_APPLY_DOCKING_LEND_FAILED_AUDIT("lendApplyDockingLendFailedAudit", "借款失败后风控"),
    LEND_APPLY_DOCKING_LEND_FAILED_AUDIT_REJECTED("lendApplyDockingLendFailedAuditRejected", "借款失败后风控拒绝"),

    /**
     * 借款订单Confirm
     */
    LEND_APPLY_STAGE_ORDER_CONFIRM_DEFAULT("lendApplyStageOrderConfirmDefault", "借款订单Confirm「通用」"),
    LEND_APPLY_STAGE_ORDER_CONFIRM_FLASH_PAY("lendApplyStageOrderConfirmFlashPay", "借款订单Confirm「闪付」"),
    LEND_APPLY_FOCUS_LOAN_ZHX_CONFIRM("lendApplyFocusLoanZhxConfirm", "Confirm「FOCUS_LOAN_ZHX」"),

    /**
     * 借款hold帐 & 重建订单
     */
    LEND_APPLY_LEND_HOLD_DECISION("lendApplyLendHoldDecision", "借款hold帐决策"),
    LEND_APPLY_LEND_HOLD_WAITING("lendApplyLendHoldWaiting", "借款hold帐等待"),
    LEND_APPLY_REBUILD_APPLY_PREVIOUS("lendApplyRebuildApplyPrevious", "重建借款申请前置"),
    LEND_APPLY_REBUILD_APPLY_LIGHT_PREVIOUS("lendApplyRebuildApplyLightPrevious", "重建借款申请前置(轻)"),
    LEND_APPLY_REBUILD_APPLY_PROCESS("lendApplyRebuildApplyProcess", "重建借款申请执行"),
    LEND_APPLY_REBUILD_APPLY_V2_PROCESS("lendApplyRebuildApplyV2Process", "重建借款申请执行V2"),


    LEND_APPLY_DO_LEND_PREVIOUS("lendApplyDoLendPrevious", "放款处理前置"),
    LEND_APPLY_DO_LEND_LIMIT("lendApplyDoLendLimit", "放款处理前限流"),
    LEND_APPLY_PUSH_HOLD("lendApplyPushHold", "放款前hold"),
    LEND_APPLY_PUSH_HOLD_RELEASE("lendApplyPushHoldRelease", "放款前hold释放"),
    LEND_APPLY_DO_LEND_PREVIOUS_IP_PROXY_ROUTE("lendApplyDoLendPreviousIpProxyRoute", "放款前IP代理路由处理"),

    LEND_APPLY_DO_LEND_SUBMIT_CREDIT("lendApplyDoLendSubmitCredit", "放款增信处理"),
    LEND_APPLY_DO_LEND_SUBMIT("lendApplyDoLendSubmit", "执行放款"),
    LEND_APPLY_DO_LEND_RESULT("lendApplyDoLendResult", "放款结果回调及查询"),
    LEND_APPLY_DOCKING_LEND_PROCESS_SUCCESS_PROCEED("lendApplyDockingLendProcessSuccessProceed", "资方放款流程成功后处理"),
    LEND_APPLY_SWITCH_LEND_RECORD("lendApplySwitchLendRecord", "切换LendRecord"),
    LEND_APPLY_LEND_RESOURCE_CONFIRM("lendApplyLendResourceConfirm", "借款资源Confirm"),
    LEND_APPLY_SUCCESS_COMPLETE("lendApplySuccessComplete", "借款申请流程成功完成"),
    LEND_APPLY_NOTIFY_DOCKING_ORDER_INFO("lendApplyNotifyDockingOrderInfo", "通知docking订单信息"),
    LEND_APPLY_SPECIAL_DOCKING_LEND_FOR_MANUAL_REBUILD_ORDER("lendApplySpecialDockingLendForManualRebuildOrder", "「高危」特殊资方放款处理「手动重建订单」"),
    LEND_APPLY_LEND_RESULT_CHECK_FOR_MANUAL_REBUILD_ORDER("lendApplyLendResultCheckForManualRebuildOrder", "「高危」放款结果校验「手动重建订单」"),

    /**
     * ************************
     * API: /lend/apply/terminate
     * KEY: LendEngine_LendApply_AssetAccess_Terminate
     * ************************
     */
    LEND_APPLY_DECISION_DO_LEND_FAILED("lendApplyDecisionDoLendFailed", "决策放款失败处理"),
    LEND_APPLY_DO_LEND_FAILED_EXCEPTION_BLOCK("lendApplyDoLendFailedExceptionBlock", "放款失败异常拦截"),
    LEND_APPLY_LEND_AUDIT_FAILED_PROCEED("lendApplyLendAuditFailedProceed", "风控审核失败后置"),
    LEND_APPLY_DOCKING_LEND_PROCESS_FAILED_PROCEED("lendApplyDockingLendProcessFailedProceed", "资方放款流程失败后处理"),
    LEND_APPLY_LEND_RESOURCE_CANCEL("lendApplyLendResourceCancel", "借款资源Cancel"),
    LEND_APPLY_STAGE_ORDER_CANCEL("lendApplyStageOrderCancel", "借款订单Cancel"),
    LEND_APPLY_RECORD_MAKE_FAILURE("lendApplyRecordMakeFailure", "借款记录置失败"),

//    LEND_APPLY_DOCKING_AUDIT_SUBMIT("lendApplyDockingAuditSubmit", "资方审核提交"),
//    LEND_APPLY_DOCKING_AUDIT_RESULT("lendApplyDockingAuditResult", "资方审核结果查询"),
//    LEND_APPLY_COMMIT_AUDIT_SUCCESS_PROCEED("lendApplyCommitAuditSuccessProceed", "借款提交审核成功后置"),
//    LEND_APPLY_DOCKING_AUDIT_FAILED_PROCEED("lendApplyDockingAuditFailedProceed", "资方审核失败后置"),
//    LEND_APPLY_RESUME_LEND_PREVIOUS_CHECK("lendApplyResumeLendPreviousCheck", "继续放款前校验"),
//    LEND_APPLY_TERMINATE_PREVIOUS_CHECK("lendApplyTerminatePreviousCheck", "终止放款前置校验"),

    /**
     * ************************
     * 其他业务流程
     * ************************
     */
    LEND_COMMON_GENERAL_STRATEGY_PREVIOUS("lendCommonGeneralStrategyPrevious", "通用业务决策-执行前"),
    LEND_COMMON_GENERAL_STRATEGY_PROCEED("lendCommonGeneralStrategyProceed", "通用业务决策-执行后"),

    //授信
    LEND_APPLY_CREDIT_AUDIT_SUBMIT("lendApplyCreditAuditSubmit", "授信提交"),
    LEND_APPLY_FAILED_CREDIT_AUDIT_SUBMIT("lendApplyFailedCreditAuditSubmit", "失败授信提交"),
    LEND_APPLY_REJECT_CREDIT_AUDIT_SUBMIT("lendApplyRejectCreditAuditSubmit", "风控拒绝授信提交"),
    LEND_APPLY_CREDIT_AUDIT_RESULT("lendApplyCreditAuditResult", "授信结果获取"),
    LEND_APPLY_LIMIT_DATA_ASSEMBLE_AND_CHECK("lendApplyLimitDataAssembleAndCheck", "额度获取校验"),
    LEND_APPLY_CREDIT_AUDIT_RESULT_POLLING_DEAL("lendApplyCreditAuditResultPollingDeal", "轻资产预借款-授信轮询后处理"),
    LEND_APPLY_CREDIT_AUDIT_COMMON_SUBMIT("lendApplyCreditAuditCommonSubmit", "通用授信提交"),


    //重导轻
    LEND_APPLY_HEAVY_TO_LIGHT_PREVIOUS_CHECK("lendApplyHeavyToLightPreviousCheck", "重资产导轻资产-前置校验"),
    LEND_APPLY_HEAVY_TO_LIGHT_AFTER_CHECK("lendApplyHeavyToLightAfterCheck", "重资产导轻资产-后置额度校验"),
    LEND_APPLY_HEAVY_TO_LIGHT_AFTER_RATE_CHECK("lendApplyHeavyToLightAfterRateCheck", "重资产导轻资产-后置利率校验"),
    LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PREVIOUS("decisionDoLendHeavyToLightPrevious", "重资产导轻资产-决策流程-前置准备"),
    LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PROCEED("decisionDoLendHeavyToLightProceed", "重资产导轻资产-决策流程-决策结果处理"),
    LEND_APPLY_DECISION_DO_LEND_HEAVY_TO_LIGHT_PROCESS("decisionDoLendHeavyToLightProcess", "重资产导轻资产-决策流程-决策执行"),
    LEND_APPLY_HEAVY_TO_LIGHT_AFTER_STAGE_CHECK("lendApplyHeavyToLightAfterStageCheck", "重资产导轻资产-后置分期上下限校验"),


    // 轻资产轮询-重路由流程
    LEND_APPLY_SELECT_BANK_LIGHT_ASSET("lendApplySelectBankLightAsset", "轻资产轮询-重新路由流程处理"),


    ;

    /**
     * bizFlow节点名
     */
    @Getter
    private final String moduleName;

    /**
     * bizFlow节点描述
     */
    @Getter
    private final String moduleDescription;

    BizFlowDeclarationEnum(String moduleName, String moduleDescription) {
        this.moduleName = moduleName;
        this.moduleDescription = moduleDescription;
    }
}
