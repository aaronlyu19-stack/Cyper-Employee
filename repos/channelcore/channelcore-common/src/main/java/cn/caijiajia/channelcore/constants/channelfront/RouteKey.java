package cn.caijiajia.channelcore.constants.channelfront;

/**
 * <strong>内部路由方法</strong>
 *
 * @author wangtaotao
 */
public final class RouteKey {

    /**
     * 撞库
     */
    public static final String ACCESS = "access";
    /**
     * 进件授信
     */
    public static final String CREDIT_APPLY = "creditApply";
    /**
     * 查询授信审核结果
     */
    public static final String QUERY_CREDIT = "queryCredit";
    /**
     * 授信额度查询
     */
    public static final String CREDIT_LIMIT = "creditLimit";
    /**
     * 支持的银行列表查询
     */
    public static final String QUERY_BANK = "queryBank";
    /**
     * 获取用户已绑银行卡列表
     */
    public static final String QUERY_CARD = "queryCard";
    /**
     * 绑卡发送短信验证码
     */
    public static final String BIND_CARD = "bindCard";
    /**
     * 交易发送短信验证码
     */
    public static final String TRADE_SMS = "tradeSms";
    /**
     * 短信验证码校验
     */
    public static final String SIGNING_CARD = "signingCard";
    /**
     * 同步短信验证码校验
     */
    public static final String SIGNING_CARD_SYNC = "signingCardSync";
    /**
     * 交易短信验证码校验
     */
    public static final String TRADE_SMS_VERIFY = "tradeSmsVerify";
    /**
     * 协议列表查询
     */
    public static final String SCENE_AGREE = "sceneAgree";
    /**
     * 协议预览
     */
    public static final String CONTRACT_PREVIEW = "contractPreview";
    /**
     * 交易鉴权
     */
    public static final String LEND_CHECK = "lendCheck";
    /**
     * 借款试算
     */
    public static final String LEND_TRIAL = "lendTrial";

    /**
     * 借款提交
     */
    public static final String LEND_SUBMIT = "lendSubmit";

    /**
     * 借款查询
     */
    public static final String LEND_QUERY = "lendQuery";

    /**
     * 借款查询v2
     */
    public static final String LEND_QUERY_V2 = "lendQueryV2";

    /**
     * 还款计划
     */
    public static final String REPAY_PLAN = "repayPlan";

    /**
     * 还款试算
     */
    public static final String REPAY_TRIAL = "repayTrial";

    /**
     * 还款提交
     */
    public static final String REPAY_SUBMIT = "repaySubmit";

    /**
     * 还款查询
     */
    public static final String REPAY_QUERY = "repayQuery";

    /**
     * 当前账单
     */
    public static final String CURRENT_BILL = "currentBill";
    /**
     * 授信结果回调
     */
    public static final String CREDIT_RESULT_NOTIFY = "creditResultNotify";
    /**
     * 借款结果回调
     */
    public static final String LEND_RESULT_NOTIFY = "lendResultNotify";
    /**
     * 还款结果回调
     */
    public static final String REPAY_RESULT_NOTIFY = "repayResultNotify";

    /**
     * 还款入账回调
     */
    public static final String REPAY_ACCOUNT_NOTIFY = "repayAccountNotify";

    /**
     * 还款计划回调
     */
    public static final String REPAY_PLAN_NOTIFY = "repayPlanNotify";
    /**
     * 用户信息变更
     */
    public static final String USER_INFO_CHANGE = "userInfoChange";
    /**
     * 用户欠款查询
     */
    public static final String USER_DEBT_QUERY = "userDebtQuery";

    /**
     * 调额调价通知
     */
    public static final String AVAILABLE_QUOTA_CHANGE_NOTIFY = "availableQuotaChangeNotify";


}
