package cn.caijiajia.channelcoreapi.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * api 方法枚举
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/26
 */
@Getter
@AllArgsConstructor
public enum Method {

    //================================   撞库   =========================================
    /**
     * 撞库
     */
    ACCESS("access"),

    //================================   授信   =========================================
    /**
     * 进件申请
     */
    CREDIT_APPLY("creditApply"),
    /**
     * 单笔单批进件申请
     */
    SINGLE_CREDIT_APPLY("singleCreditApply"),
    /**
     * 进件提交
     */
    CREDIT_SUBMIT("creditSubmit"),
    /**
     * 进件结果查询
     */
    CREDIT_RESULT("creditResult"),
    /**
     * 授信额度查询
     */
    CREDIT_LIMIT("creditLimit"),
    /**
     * 异步影像件上传
     */
    ASYNC_IMAGE("asyncImage"),

    //================================   绑卡   =========================================
    /**
     * 绑卡银行卡列表申请
     */
    BIND_CARD_QUERY("bindCardQuery"),

    /**
     * 支持卡列表查询
     */
    BANK_QUERY("bankQuery"),

    /**
     * 绑卡申请
     */
    BIND_CARD("bindCard"),

    /**
     * 绑卡确认
     */
    CONFIRM_CARD("confirmCard"),

    /**
     * 用于同步资方绑卡的协议号
     */
    SYNC_CARD_AGREEMENT_NO("syncCardAgreementNo"),

    /**
     * 设置默认卡
     */
    SET_DEFAULT_CARD("setDefaultCard"),

    /**
     * 解绑卡
     */
    UN_BIND_CARD("unBindCard"),

    /**
     * 检查是否需要绑卡
     */
    CHECK_BIND_CARD("checkBindCard"),

    /**
     * 查询是否需要绑卡,需要绑卡直接发起
     */
    CHECK_AND_BIND_CARD("checkAndBindCard"),

    /**
     * 重发验证码（借还款交易中）
     */
    RE_SEND_CODE_IN_TRADE("reSendCodeInTrade"),

    //================================   借款   =========================================
    /**
     * 借款前置检查
     */
    LEND_CHECK("lendCheck"),

    /**
     * 借款试算
     */
    LEND_TRIAL("lendTrial"),

    /**
     * 无uid借款试算
     */
    NO_UID_LEND_TRIAL("noUidLendTrial"),

    /**
     * 携程借款试算
     */
    TRIP_LEND_TRIAL("tripLendTrial"),

    /**
     * 借款提交
     */
    LEND_SUBMIT("lendSubmit"),

    /**
     * 借款结果查询
     */
    LEND_RESULT_QUERY("lendResultQuery"),
    
    /**
     * 融担借款审核
     */
    LEND_GUARANTEE_REVIEW("lendGuaranteeReview"),
    
    /**
     * 融担借款审核结果查询
     */
    LEND_GUARANTEE_RESULT_QUERY("lendGuaranteeResultQuery"),
    
    /**
     * 融担放款通知
     */
    GUARANTEE_LOAN_NOTIFY("guaranteeLoanNotify"),

    /**
     * 还款计划查询
     */
    REPAY_PLAN_QUERY("repayPlanQuery"),

    //================================   还款   =========================================
    /**
     * 还款试算
     */
    REPAY_TRIAL("repayTrial"),

    /**
     * 还款提交
     */
    REPAY_SUBMIT("repaySubmit"),
    /**
     * 还款提交
     */
    REPAY_MULTIPLE_ORDER_SUBMIT("repayMultipleOrderSubmit"),
    /**
     * 还款通知
     */
    REPAY_NOTICE("repayNotify"),

    /**
     * 还款结果查询
     */
    REPAY_RESULT("repayResult"),

    /**
     * 提审请求
     */
    GUARANTEE_APPLY("guaranteeApply"),

    /**
     * 融担代扣申请
     */
    GUARANTEE_DEDUCT_APPLY("guaranteeDeductApply"),

    //================================   协议   =========================================
    /**
     * 获取协议页面地址
     */
    CONTRACT_PAGE_URL("contractPage"),

    /**
     * 协议列表查询
     */
    CONTRACT_LIST("contractListQuery"),
    /**
     * 携程协议列表查询
     */
    TRIP_CONTRACT_LIST("tripContractListQuery"),

    /**
     * 借款半流程
     */
    LEND_API_HALF("lendApiHalf"),

    //================================   账户   =========================================
    /**
     * 融担额度恢复
     */
    GUARANTEE_ACCOUNT_LIMIT_RECOVER("guaranteeLimitRecover"),
    /**
     * 融担账户调整通知
     */
    GUARANTEE_ACCOUNT_ADJUST_NOTIFY("guaranteeAccountAdjustNotify"),
    /**
     * 融担账户调整申请
     */
    GUARANTEE_ACCOUNT_ADJUST_APPLY("guaranteeAccountAdjustApply"),
    /**
     * 融担账户调整申请
     */
    GUARANTEE_ACCOUNT_ADJUST_QUERY("guaranteeAccountAdjustQuery"),

    //================================   结清证明   =========================================
    /**
     * 结清证明申请
     */
    SETTLE_CERT_APPLY("settleCertApply"),
    /**
     * 结清证明查询
     */
    SETTLE_CERT_QUERY("settleCertQuery"),

    ;

    private final String method;
}
