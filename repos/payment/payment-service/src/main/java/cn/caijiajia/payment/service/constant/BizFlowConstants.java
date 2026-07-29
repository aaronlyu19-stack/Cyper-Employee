package cn.caijiajia.payment.service.constant;

/**
 * 业务流常量类
 *
 * @date 2021-08-31 10:39
 */
public class BizFlowConstants {

    /**
     * 业务流 key
     * key 命名规则：系统_交易类型_V版本号
     * 常量命名规则：前缀(KEY_)业务流 key
     * --------------------------------------------------------- begin
     */
    /**
     * 代扣业务流
     */
    public static final String KEY_PAYMENT_USERPAY_V1_0_0 = "Payment_UserPay_V1.0.0";

    /**
     * 获取可用渠道列表业务流
     */
    public static final String KEY_PAYMENT_CHANNELROUTER_V1_0_0 = "Payment_ChannelRouter_V1.0.0";

    /**
     * 转账业务流
     */
    public static final String KEY_PAYMENT_MERCHPAY_V3_0_0 = "Payment_MerchPay_V3.0.0";

    /**
     * 代付子流程：开户
     */
    public static final String KEY_PAYMENT_MERCHPAY_OPEN_ACCOUNT_V1_0_0 = "PAYMENT_MERCHPAY_OPEN_ACCOUNT_V1.0.0";

    /**
     * 同步签约记录业务流
     */
    public static final String KEY_PAYMENT_SIGNCONTRACT_SYNC_V1_0_0 = "Payment_SignContract_Sync_V1.0.0";

    /**
     * 代收成功后分账流程
     */
    public static final String KEY_PAYMENT_USERPAY_LEDGER_ACCOUNT_V1_0_0 = "Payment_UserPay_Ledger_Account_V1.0.0";


    public static final String KEY_PAYMENT_USERPAY_CHANNEL_ROUTER_V1_0_0 = "PF-tradebiz-userpay-channelrouter-v100";
    /**
     * 业务流 key
     * key 命名规则：系统_交易类型_V版本号
     * ----------------------------------------------------------- end
     */


    /**
     * 业务流节点 bean name 常量
     * process命名：业务场景+数字(6位)+[V版本号]，demo：userpay000100
     * process命名：业务场景+子场景+数字(6位)+[V版本号]，demo：userpay000100
     * userpay：代收
     * settle：代收成功后结算
     * ledgerAccount: 代收成功后异步分账
     * 数字(6位)：前两位节点类型（参数检查-10，参数转换bo->resp 20，三方交互-30，内部处理-40，调用同步子流程-50，调用异步子流程-51）
     * --------------------------------------------------------- begin
     */

    public static final String PROCESS_USER_PAY_PROCESS_NODE_100100 = "userpay100100";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_300100 = "userpay300100";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_300101 = "userpay300101";
    /**
     * 代收 sparking 策略，bizflow 中直接执行 sparking 节点
     */
    public static final String PROCESS_USER_PAY_PROCESS_NODE_300102 = "userpay300102";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400100 = "userpay400100";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400101 = "userpay400101";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400102 = "userpay400102";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400103 = "userpay400103";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400104 = "userpay400104";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400105 = "userpay400105";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400106 = "userpay400106";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400107 = "userpay400107";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400108 = "userpay400108";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_100101 = "userpay100101";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400109 = "userpay400109";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400110 = "userpay400110";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400111 = "userpay400111";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400112 = "userpay400112";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_400113 = "userpay400113";
    
    public static final String PROCESS_USER_PAY_PROCESS_NODE_400114 = "userpay400114";

    public static final String PROCESS_USER_PAY_PROCESS_NODE_510100 = "userpay510100";

    /**
     * ========================================= 代收成功后分账子流程 begin =========================================
     */
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_100100 = "userpayLedgerAccount100100";
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_400100 = "userpayLedgerAccount400100";
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_300100 = "userpayLedgerAccount300100";
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_400101 = "userpayLedgerAccount400101";
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_300101 = "userpayLedgerAccount300101";
    public static final String PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_400102 = "userpayLedgerAccount400102";
    /**
     * ========================================= 代收成功后分账子流程 end ===========================================
     */

    /**
     * ========================================= 代付流程 begin =====================================================
     */
    // 代付预处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400101 = "merchPay400101";
    // 付款参数填充，bizCode配置信息，商户号信息，付款账号信息，收款账号信息
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400111 = "merchPay400111";
    // 代付策略前置处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400104 = "merchPay400104";
    // 代付策略结果处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400105 = "merchPay400105";
    // 审批流前置处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400106 = "merchPay400106";
    // 审批流结果处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400107 = "merchPay400107";
    // 渠道代付前置处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400108 = "merchPay400108";
    // 渠道代付结果处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400109 = "merchPay400109";
    // 代付结果处理
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400110 = "merchPay400110";
    // 代付成功后异步流程
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_510100 = "merchPay510100";
    // 代付结果消息
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_300101 = "merchPay300101";
    // 查询账户余额
    public static final String PROCESS_MERCH_PAY_PROCESS_NODE_400112 = "merchPay400112";
    /**
     * ========================================= 代付流程 end =======================================================
     */

    /**
     * ========================================= 代付渠道获取流程 begin =============================================
     */
    // 400101-策略前置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400101 = "merchPayCR400101";
    // 400102-策略执行结果后置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400102 = "merchPayCR400102";
    // 400103-使用默认配置
    public static final String PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400103 = "merchPayCR400103";
    // 400104-渠道筛选规则
    public static final String PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400104 = "merchPayCR400104";
    // 400105-构建渠道筛选结果
    public static final String PROCESS_MERCH_PAY_CHANNEL_ROUTER_PROCESS_NODE_400105 = "merchPayCR400105";
    /**
     * ========================================= 代付渠道获取流程 end ===============================================
     */

    /**
     * ========================================= 渠道代付流程 begin =================================================
     */
    // 400101-渠道限流
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400101 = "merchPayCP400101";
    // 400102-代付申请前置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400102 = "merchPayCP400102";
    // 300100-代付申请
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_300100 = "merchPayCP300100";
    // 400103-代付申请后置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400103 = "merchPayCP400103";
    // 400104-代付结果查询前置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400104 = "merchPayCP400104";
    // 300101-代付结果查询
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_300101 = "merchPayCP300101";
    // 400105-代付结果查询后置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400105 = "merchPayCP400105";
    // 400106-代付结果构建
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400106 = "merchPayCP400106";
    // 400107-代付申请前置处理
    public static final String PROCESS_MERCH_PAY_CHANNEL_PAY_PROCESS_NODE_400107 = "merchPayCP400107";
    /**
     * ========================================= 渠道代付流程 end ===================================================
     */

    /**
     * ========================================= 审批流程 begin =====================================================
     */
    // 400101-审批前置
    public static final String PROCESS_APPROVAL_PROCESS_NODE_400101 = "approvalProcess400101";
    // 300100-审批
    public static final String PROCESS_APPROVAL_PROCESS_NODE_300100 = "approvalProcess300100";
    // 400102-审批结果查询前置
    public static final String PROCESS_APPROVAL_PROCESS_NODE_400102 = "approvalProcess400102";
    // 400103-审批结果查询
    public static final String PROCESS_APPROVAL_PROCESS_NODE_400103 = "approvalProcess400103";
    // 400104-审批结果后置处理
    public static final String PROCESS_APPROVAL_PROCESS_NODE_400104 = "approvalProcess400104";
    /**
     * ========================================= 审批流程 end =======================================================
     */

    /**
     * ========================================= 渠道开户流程 begin =================================================
     */
    // 400101-代付开户前置处理
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_400101 = "merchPayOA400101";
    // 300100-代付开户申请
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_300100 = "merchPayOA300100";
    // 400102-代付开户申请后置处理
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_400102 = "merchPayOA400102";
    // 400103-代付开户结果查询前置处理
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_400103 = "merchPayOA400103";
    // 300101-代付开户结果查询
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_300101 = "merchPayOA300101";
    // 400104-代付开户结果查询后置处理
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_400104 = "merchPayOA400104";
    // 400105-代付开户结果构建
    public static final String PROCESS_MERCH_PAY_OPEN_ACCOUNT_PROCESS_NODE_400105 = "merchPayOA400105";
    /**
     * ========================================= 渠道开户流程 end ===================================================

    /**
     * ========================================= 代收支付路由流程 begin =====================================================
     */
    // 400101-参数填充
    public static final String PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400101 = "userpayChannelRouter400101";
    // 400102-策略入参构建
    public static final String PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400102 = "userpayChannelRouter400102";
    // 400103-策略出参解析
    public static final String PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400103 = "userpayChannelRouter400103";
    // 400104-构建流程出参
    public static final String PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400104 = "userpayChannelRouter400104";
    /**
     * ========================================= 代收支付路由流程 end =======================================================
     */

    public static final String PROCESS_SIGN_CONTRACT_PROCESS_NODE_100100 = "signcontract100100";

    public static final String PROCESS_SIGN_CONTRACT_PROCESS_NODE_300101 = "signcontract300101";

    public static final String PROCESS_SIGN_CONTRACT_PROCESS_NODE_400102 = "signcontract400102";

    public static final String PROCESS_SIGN_CONTRACT_PROCESS_NODE_200103 = "signcontract200103";
    /**
     * 业务流节点 bean name 常量
     * process命名：业务场景+数字(6位)+[V版本号]，demo：userpay000100
     * 数字(6位)：前两位节点类型（参数检查-10，参数转换bo->resp 20，三方交互-30，内部处理-40，调用同步子流程-50，调用异步子流程-51）
     * ----------------------------------------------------------- end
     */


    /**
     * 业务流节点 bean name 常量
     * process命名：业务场景+数字(6位)+[V版本号]，demo：userpay000100
     * process命名：业务场景+子场景+数字(6位)+[V版本号]，demo：userpay000100
     * userpay：代收
     * settle：代收成功后结算
     * ledgerAccount: 代收成功后异步分账
     * 数字(6位)：前两位节点类型（参数检查-10，参数转换bo->resp 20，三方交互-30，内部处理-40，调用同步子流程-50，调用异步子流程-51）
     * --------------------------------------------------------- begin
     */
    // 提现参数检查
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_100100 = "withdraw100100";

    // 提现申请
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_300100 = "withdraw300100";

    // 提现结果查询
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_300101 = "withdraw300101";

    // 提现预处理
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_400100 = "withdraw400100";

    // 参数填充
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_400103 = "withdraw400103";

    // 提现结果处理
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_400110 = "withdraw400110";

    // 预留节点
    public static final String PROCESS_WITHDRAW_PROCESS_NODE_400130 = "withdraw400130";
    /**
     * 业务流节点 bean name 常量
     * process命名：业务场景+数字(6位)+[V版本号]，demo：userpay000100
     * process命名：业务场景+子场景+数字(6位)+[V版本号]，demo：userpay000100
     * userpay：代收
     * settle：代收成功后结算
     * ledgerAccount: 代收成功后异步分账
     * 数字(6位)：前两位节点类型（参数检查-10，参数转换bo->resp 20，三方交互-30，内部处理-40，调用同步子流程-50，调用异步子流程-51）
     * --------------------------------------------------------- end
     */



    /**
     * 业务流程参数 key
     * 常量命名规则：前缀(FACT_)业务流 key
     * --------------------------------------------------------- begin
     */
    /**
     * 参数非法，value：boolean 值，true-非法；false-成功
     */
    public static final String FACT_PARAM_ILLEGAL = "paramIllegal";

    /**
     * 渠道列表大小 value：int 值
     */
    public static final String FACT_CHANNEL_LIST_SIZE = "channelListSize";

    /**
     * 需要轮训，value：boolean 值，true-需要；false-不需要
     */
    public static final String FACT_NEED_LOOP = "needLoop";

    /**
     * 当前渠道，value：${@link cn.caijiajia.payment.common.constant.ThirdPartyChannel}
     */
    public static final String FACT_CURRENT_CHANNEL = "currentChannel";

    /**
     * 渠道交易结果，value：SUCCESS, FAILED
     */
    public static final String FACT_CHANNEL_TRANS_RESULT = "channelTransResult";

    /**
     * 代签结果，value：SUCCESS, FAILED
     */
    public static final String FACT_SIGN_RESULT = "signResult";

    /**
     * 协议签约结果，value：SUCCESS, FAILED
     */
    public static final String FACT_SIGN_CONTRACT_RESULT = "signContractResult";

    /**
     * 使用默认配置，value：boolean 值，true-需要；false-不需要
     */
    public static final String FACT_USE_DEFAULT_CONFIG = "useDefaultConfig";
    /**
     * 业务流程参数 key
     * ----------------------------------------------------------- end
     */

}
