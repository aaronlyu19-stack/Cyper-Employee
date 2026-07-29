package cn.caijiajia.payment.common.configuration.entity.switchkey;

import cn.caijiajia.payment.common.configuration.entity.CommonSwitch;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;

/**
 * 用于简单开关枚举
 *
 * @author liMingLiang
 * @date 2019-04-16
 */
public enum FunSwitchCode {

    /**
     * preUserPay接口升级
     */
    WECHAT_REFUND_SQL(CommonSwitch.of("weChatRefundSql")),
    NOWPAY_URL_ENCODE(CommonSwitch.of("nowPayUrlEncode")),
    CMBC_PAY_V2(CommonSwitch.of("cmbcPayV2")),
    CREDIT_REPAY(CommonSwitch.of("creditRepay")),
    EMAIL(CommonSwitch.of("email")),
    CLEANING_FAILED_TRANS_LOG(CommonSwitch.of("cleaningFailedTransLog")),
    LIANLIANPAY_CONTRACT_FUNCTION(CommonSwitch.of("lianlianpayContractFunction")),
    ALLIN_MERCH_PAY_SUPPORT_DEBIT(CommonSwitch.of("allinMerchPaySupportDebit")),
    BAIDUPAY_CONTRACT_FUNCTION(CommonSwitch.of("baidupayContractFunction")),

    /**
     * 订单表迁移灰度 --------------------------------------- start
     */

    /**
     * kms灰度开关 --------------------------------------- start
     */
    // 使用 kms 证书 by 商户号维度灰
    USE_KMS_CERT_SWITCH(CommonSwitch.of("useKmsCertSwitch")),

    // kms证书切换到非加密证书
    KMS_USE_OLD_CERT_SWITCH(CommonSwitch.of("kmsUseOldCertSwitch")),

    // 加载 kms 证书 by 商户号维度灰
    LOAD_KMS_CERT_SWITCH(CommonSwitch.of("loadKmsCertSwitch")),
    /**
     * kms灰度开关 --------------------------------------- end
     */

    /**
     * /userPay 老的三方分账是否校验金额 -------------------- start
     */
    USER_PAY_CHECK_SHARE_AMOUNT(CommonSwitch.of("userPayCheckShareAmount")),
    /**
     * /userPay 老的三方分账是否校验金额 -------------------- end
     */

    /**
     * cmbc限流开关 --------------------------------------- start
     */
    CMBC_MERCH_PAY_APPLY_OPEN_RATELIMIT(CommonSwitch.of("cmbcMerchPayApplyOpenRatelimit")),
    CMBC_MERCH_PAY_QUERY_OPEN_RATELIMIT(CommonSwitch.of("cmbcMerchPayQueryOpenRatelimit")),
    CMBC_MERCH_PAY_OPEN_RATELIMIT(CommonSwitch.of("cmbcMerchPayOpenRatelimit")),
    /**
     * cmbc限流开关 --------------------------------------- end
     */

    /**
     * 渠道路由开关 --------------------------------------- start
     * true: 打开
     * false: 关闭
     */
    // 支付路由
    PAY_CHANNEL_ROUTER_SWITCH(CommonSwitch.of("payChannelRouterSwitch")),
    // 银行卡鉴权
    BANK_CARD_AUTH_CHANNEL_ROUTER_SWITCH(CommonSwitch.of("bankCardAuthChannelRouterSwitch")),
    // 协议签约
    CONTRACT_SIGN_CHANNEL_ROUTER_SWITCH(CommonSwitch.of("contractSignChannelRouterSwitch")),
    /**
     * 渠道路由开关 --------------------------------------- end
     */

    /**
     * 协议签约轮询开关
     */
    CONTRACT_SIGN_CHANNEL_POLLING_SWITCH(CommonSwitch.of("contractSignChannelPollingSwitch")),
    /**
     * 从蚁盾获取支持的银行名称
     */
    CHANNEL_SUPPORT_BANK_NAME_LIST_SWITCH(CommonSwitch.of("channelSupportBankNameListSwitch")),
    /**
     * 使用成功验卡缓存的开关
     */
    USE_SUCCESSFUL_VERIFICATION_CARD_CACHE_SWITCH(CommonSwitch.of("useSuccessfulVerificationCardCacheSwitch")),

    /**
     * 中金支付灰度开关开关 --------------------------------------- start
     */
    /**
     * 代扣灰度开关，by bizSerial
     */
    CPCN_PAY_SWITCH(CommonSwitch.of("cpcnPaySwitch")),
    /**
     * 协议支付灰度开关，by bizSerial
     */
    CPCN_CONTRACT_PAY_SWITCH(CommonSwitch.of("cpcnContractPaySwitch")),
    /**
     * 中金支付灰度开关开关 --------------------------------------- end
     */

    /**
     * 渠道轮询返回码限制开关
     */
    CHANNEL_POLLING_RESP_CODE_LIMIT_SWITCH(CommonSwitch.of("channelPollingRespCodeLimitSwitch")),

    /**
     * cmbc 查询重构开关
     */
    CMBC_QUERY_RESULT_DEAL_SWITCH(CommonSwitch.of("cmbcQueryResultDealSwitch")),

    /**
     * cmbc 网银贷记查询重构开关
     */
    CMBC_PAY_RESULT_QUERY_RESULT_DEAL_SWITCH(CommonSwitch.of("cmbcPayResultQueryResultDealSwitch")),

    /**
     * /getAppPayParams 接口订单表迁移开关，by bizSerial
     */
    GET_APP_PAY_PARAMS_SWITCH_BY_UID(CommonSwitch.of("getAppPayParamsByUidSwitch")),
    GET_APP_PAY_PARAMS_SWITCH_BY_BIZSERIAL(CommonSwitch.of("getAppPayParamsByBizSerialSwitch")),


    /**
     * /getAppPayParamsV2 接口订单表迁移开关，by uid
     */
    GET_APP_PAY_PARAMS_V2_SWITCH(CommonSwitch.of("getAppPayParamsV2Switch")),

    /**
     * 现在支付getAppPayParams接口中查询trans_log 开关
     */
    APP_PAY_USER_PAY_STOP_SEARCH_TRANS_LOG_SWITCH(CommonSwitch.of("appPayUserPayStopSearchTransLogSwitch")),

    /**
     * 微信getAppPayParams接口中查询trans_log 开关
     */
    WECHAT_APP_PAY_USER_PAY_STOP_SEARCH_TRANS_LOG_SWITCH(CommonSwitch.of("wechatAppPayUserPayStopSearchTransLogSwitch")),


    /**
     * /appPayRefund 接口开关
     */
    APP_PAY_REFUND_SWITCH(CommonSwitch.of("appPayRefundSwitch")),

    /**
     * /appPayRefund 接口中查询trans_log 开关
     */
    APP_PAY_REFUND_STOP_SEARCH_TRANS_LOG_SWITCH(CommonSwitch.of("appPayRefundStopSearchTransLogSwitch")),

    /**
     * /wechat/transfers 接口开关
     */
    WE_CHAT_TRANSFERS_SWITCH(CommonSwitch.of("wechatTransfersSwitch")),

    /**
     * 同步交易结果新老逻辑开关
     */
    SYNC_PAYMENT_TRANS_RESULT_JOB_V2_SWITCH(CommonSwitch.of("syncPaymentTransResultJobV2Switch")),

    /**
     * 还款message转换hbCode时的埋点开关
     */
    REPAY_MESSAGE_HB_CODE_METRIC_SWITCH(CommonSwitch.of("repayMessageHbCodeMetricSwitch")),


    /**
     * 京东协议签约灰度
     */
    JD_CONTRACT_PAY_SWITCH(CommonSwitch.of("jdContractPaySwitch")),

    /**
     * 京东代扣流程中若协议签约记录不存在是否从京东同步协议签约信息开关
     * true：同步
     * false：不同步
     */
    JD_USER_PAY_SYNC_SIGN_CONTRACT_INFO_SWITCH(CommonSwitch.of("jdUserPaySyncSignContractInfoSwitch")),

    /**
     * 易宝协议签约灰度
     */
    YEE_CONTRACT_PAY_SWITCH(CommonSwitch.of("yeeContractPaySwitch")),

    /**
     * 代扣回调开关
     */
    MERCH_PAY_RESULT(CommonSwitch.of("merchPayResult")),

    /**
     * 查询支付交易从库数据开关
     */
    QUERY_PAYMENT_TRANS_SLAVE(CommonSwitch.of("queryPaymentTransSlave")),

    /**
     * 从 card 获取 card_bin 校验卡长度
     */
    GET_CARD_BIN_VALIDATE_CARD_LENGTH_SWITCH(CommonSwitch.of("getCardBinValidateCardLengthSwitch")),


    /**
     * 支付宝接入  ------------------------------------ begin
     */
    // 新逻辑开关，by channel
    GET_APP_PARAM_NEW_LOGIC_SWITCH(CommonSwitch.of("getAppParamNewLogicSwitch")),

    // 是否异步查询支付宝签约状态
    ASYNC_GET_ALIPAY_SIGN_RESULT_SWITCH(CommonSwitch.of("asyncAlipaySignResultSwitch")),
    // 是否异步查询支付宝签约状态空跑开关
    ASYNC_GET_ALIPAY_SIGN_RESULT_DRY_RUN_SWITCH(CommonSwitch.of("asyncAlipaySignResultDryRunSwitch")),
    /**
     * 支付宝接入  ------------------------------------ end
     */

    /**
     * bizCode 配置代付渠道包好多个 且 包含百度渠道，则使用百度渠道
     */
    MERCH_PAY_USE_BAIDUFULLCARDPAY(CommonSwitch.of("mechPayUseBaidufullcardpay")),

    BAI_DU_LOG_BAIDUFULLCARDPAY(CommonSwitch.of("baiDuLog")),

    SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE(CommonSwitch.of("repeatSignContractChangeMobile")),

    /**
     * 代收使用新流程，uid 维度 入口
     */
    USER_PAY_NEW_BIZ_FLOW(CommonSwitch.of("userPayNewBizFlow")),

    /**
     * 代收使用新流程，realChannel 下 uid，规则：realChannel-uid
     */
    USER_PAY_NEW_BIZ_FLOW_REAL_CHANNEL_UID(CommonSwitch.of("userPayNewBizFlowRealChannelUid")),

    /**
     * 代收发送结果消息
     */
    USER_PAY_SEND_RESULT_MESSAGE_UID(CommonSwitch.of("userPaySendResultMessageUid")),

    /**
     * 代收发送结果消息，by async
     */
    USER_PAY_SEND_RESULT_MESSAGE_ASYNC(CommonSwitch.of("userPaySendResultMessageAsync")),

    /**
     * 代收发送结果消息，by async 下 uid
     */
    USER_PAY_SEND_RESULT_MESSAGE_ASYNC_UID(CommonSwitch.of("userPaySendResultMessageAsyncUid")),

    /**
     * 还享花合并出款账号
     */
    MERCH_PAY_ENJOY_MERGE_PAY_REAL_BIZ_CODE(CommonSwitch.of("merchPayEnjoyMergeRealBizCode")),

    /**
     * 还享花合并出款账号-uid
     */
    MERCH_PAY_ENJOY_MERGE_PAY_REAL_BIZ_CODE_UID(CommonSwitch.of("merchPayEnjoyMergeRealBizCodeUid")),

    /**
     * card 参数缺失从支付渠道同步信息开关
     */
    BANK_INFO_FULL_PARAM_CARD_BIN_PAY_CHANNEL(CommonSwitch.of("bankInfoFullParamCardBinPayChannel")),

    /**
     * 支付宝SDK支付并签约，是否签约开关
     */
    ALIPAY_SDK_PAY_SIGN_CONTRACT(CommonSwitch.of("alipaySdkPaySignContract")),

    /**
     * 代付新流程开关，接口名称
     */
    MERCH_PAY_V3_INTERFACE_ID(CommonSwitch.of("merchPayV3InterfaceId")),

    /**
     * 代付新流程开关，bizCode-uid
     */
    MERCH_PAY_V3_BIZ_CODE_UID(CommonSwitch.of("merchPayV3BizCodeUid")),

    /**
     * 发送代付结果消息，bizCode
     */
    MERCH_PAY_SEND_RESULT_MESSAGE_BIZ_CODE(CommonSwitch.of("merchPaySendResultMessageBizCode")),

    /**
     * 微信sdk接口是否落trans_detail
     */
    WEIXINPAY_INSERT_TRANS_LOG_DETAIL(CommonSwitch.of("weixinpayInsertTransLogDetail")),

    /**
     * 代收主流程添加 payment_trans 交易状态判断是否继续轮询，防超扣
     * true：打开，false：关闭
     */
    USER_PAY_FLOW_400101_PAYMENTTRANS_RESULT(CommonSwitch.of("userPayFlow400101PaymentTransResult")),

    /**
     * searchLog 接口添加分账信息
     */
    SEARCH_LOG_ADD_SHARE_MERCH_INFO(CommonSwitch.of("searchLogAddShareMerchInfo")),

    /**
     * user_pay 及 async_user_pay 接口返回分账商户号信息
     */
    USER_PAY_ADD_SHARE_MERCH_INFO(CommonSwitch.of("userPayAddShareMerchInfo")),

    /**
     * 支付宝-SDK签约灰度开关
     */
    ALIPAY_SDK_SIGN_CONTRACT_UID(CommonSwitch.of("aliPaySdkSignContractUid")),

    /**
     * 支付宝-SDK支付并签约
     */
    ALIPAY_SDK_SIGN_CONTRACT_USER_PAY_UID(CommonSwitch.of("aliPaySdkSignContractUserPayUid")),

    /**
     * 代付不需要返回审批单号开关，true：不返回，false：返回
     */
    MERCH_PAY_NO_RETURN_BPM_INFO(CommonSwitch.of("merchPayNoReturnBpmInfo")),

    /**
     * bizflow 1.5 升级开关 -------------------- begin
     */
    // payment 代扣流程 Payment_UserPay_V1.0.0 --> PF-tradebizPayment_UserPay_V1.0.0_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_USERPAY(CommonSwitch.of("tradeBizPaymentUserPay")),
    // payment 代付3.0 Payment_MerchPay_V3.0.0 --> PF-tradebizPayment_MerchPay_V3.0.0_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_MERCHPAY(CommonSwitch.of("tradeBizPaymentMerchPay")),
    // payment 代扣异步流程
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_LEDGER_ACCOUNT(CommonSwitch.of("tradeBizPaymentLedgerAccount")),

    // 渠道支持的银行名称列表 channel_support_bank_name_list --> PF-tradebizchannel_support_bank_name_list_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZCHANNEL_SUPPORTBANK(CommonSwitch.of("tradeBizChannelSupportBank")),
    // 协议签约渠道路由 payment_contract_sign_channel_router --> PF-tradebizpayment_contract_sign_channel_router_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_CONTRACT_SIGN_CHANNEL(CommonSwitch.of("tradeBizPaymentContractSignChannel")),
    // 银行卡鉴权渠道路由 payment_bank_card_authentication_channel_router --> PF-tradebizpayment_bank_card_authentication_channel_router_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_BANK_CARD_AUTHENTICATION_CHANNEL(CommonSwitch.of("tradeBizPaymentBankCardAuthenticationChannel")),
    // 支付渠道路由 payment_pay_channel_router --> PF-tradebizpayment_pay_channel_router_migrate
    BIZ_FLOW_KEY_V15_TRADEBIZPAYMENT_PAY_CHANNEL(CommonSwitch.of("tradeBizPaymentPayChannel")),

    // cmbc云直连 查询账号交易信息
    GET_CMBCYZLPAY_TRANS_INFO(CommonSwitch.of("getCmbcyzlPayTransInfo")),

    /**
     * 不需要校验
     */
    MERCH_ID_INFO_NO_CHECK(CommonSwitch.of("merchIdInfoNoCheck")),

    /**
     * bizflow 1.5 升级开关 -------------------- end
     */

    /**
     * 代付交易，代付方式为合并出款交易结果查询优先从同批次终态交易查询
     */
    MERCH_PAY_MERGEPAY_RESULT_SYNC_HIS_TRANS(CommonSwitch.of("merchPayMergePayResultSyncHisTrans")),

    /**
     * 接口下线 ----------- begin -----------
     */
    INTERFACE_OFFLINE_ACCOUNT_CONTROLLER_GETUSERPAYTOTAL(CommonSwitch.of("accountControllerGetUserpayTotal")),
    INTERFACE_OFFLINE_ACCOUNT_CONTROLLER_GETABNORMALPAYCOUNT(CommonSwitch.of("accountControllerGetAbnormalPayCount")),
    INTERFACE_OFFLINE_ACCOUNT_CONTROLLER_GETABNORMALPAYINFO(CommonSwitch.of("accountControllerGetAbnormalPayInfo")),
    INTERFACE_OFFLINE_ACCOUNT_CONTROLLER_GETABNORMALPAYINFO2(CommonSwitch.of("accountControllerGetAbnormalPayInfo2")),

    INTERFACE_OFFLINE_BANKINFOCONTROLLER_GETBANKINFO(CommonSwitch.of("bankInfoControllerGetBankInfo")),
    INTERFACE_OFFLINE_BANKINFOCONTROLLER_BANKNAME(CommonSwitch.of("bankInfoControllerBankName")),
    INTERFACE_OFFLINE_BANKINFOCONTROLLER_GETBANKINFOBYPOST(CommonSwitch.of("bankInfoControllerGetBankInfoBypost")),

    INTERFACE_OFFLINE_PAYMENTMGRCONTROLLER_SAVETRANSMESSAGE(CommonSwitch.of("paymentMgrControllerSaveTransMessage")),
    INTERFACE_OFFLINE_PAYMENTMGRCONTROLLER_UPDATETRANSMESSAGE(CommonSwitch.of("paymentMgrControllerUpdateTransMessage")),
    INTERFACE_OFFLINE_PAYMENTMGRCONTROLLER_GETTRANSMESSAGELOGS(CommonSwitch.of("paymentMgrControllerGetTransMessageLogs")),
    INTERFACE_OFFLINE_PAYMENTMGRCONTROLLER_FETCHSUCCESSTRANSLOG(CommonSwitch.of("paymentMgrControllerFetchSuccessTransLog")),

    INTERFACE_OFFLINE_CORPORATEMERCHPAYCONFIGITEMADD(CommonSwitch.of("corporateMerchPayConfigItemAdd")),
    INTERFACE_OFFLINE_CORPORATEMERCHPAYCONFIGITEMDELETE(CommonSwitch.of("corporateMerchPayConfigItemDelete")),
    INTERFACE_OFFLINE_CORPORATEMERCHPAYCONFIGITEMUPDATE(CommonSwitch.of("corporateMerchPayConfigItemUpdate")),
    INTERFACE_OFFLINE_CORPORATEMERCHPAYCONFIGITEMQUERYLIST(CommonSwitch.of("corporateMerchPayConfigItemQueryList")),
    INTERFACE_OFFLINE_CORPORATEMERCHPAYDROPDOWNLIST(CommonSwitch.of("corporateMerchPayDropDownList")),
    INTERFACE_OFFLINE_GETNOTNULLWITHHOLDCONFIG(CommonSwitch.of("getNotNullWithholdConfig")),
    INTERFACE_OFFLINE_SAVENOTNULLWITHHOLDCONFIG(CommonSwitch.of("saveNotNullWithholdConfig")),

    INTERFACE_OFFLINE_MERCHPAYSUBMIT(CommonSwitch.of("merchPaySubmit")),
    INTERFACE_OFFLINE_MERCHPAYRESULT(CommonSwitch.of("merchPayResult")),
    INTERFACE_OFFLINE_ACCOUNTQUERY(CommonSwitch.of("accountQuery")),

    INTERFACE_OFFLINE_MERCHANTTRADESTATISTICS(CommonSwitch.of("merchantTradeStatistics")),

    INTERFACE_OFFLINE_QUERYRECONLOG(CommonSwitch.of("queryReconLog")),

    INTERFACE_OFFLINE_TRADELOGMGRCONTROLLER_QUERYTRADELOGLIST(CommonSwitch.of("queryTradeLogList")),

    /**
     * 代收提现
     */
    USER_PAY_COLLECTION_WITHDRAW_CHANNEL_MERCHID(CommonSwitch.of("userPayCollectionWithdrawChannelMerchId")),

    /**
     * user pay fact 参数清理开关
     */
    CLEARING_USER_PAY_FACT_PARAM(CommonSwitch.of("clearingUserPayFactParam")),

    /**
     * merch pay fact 参数清理开关
     */
    CLEARING_MERCH_PAY_FACT_PARAM(CommonSwitch.of("clearingMerchPayFactParam")),

    // 协议签约-发码接口，查询成功签约记录灰度开关
    SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID(CommonSwitch.of("signContractSearchSuccessSignContract_GrayUid")),

    // 代收是否更新落协议签约记录打标事件
    USER_PAY_SAVE_ADD_RE_SIGN_CONTRACT_EVENT_GRAY_CHANNEL(CommonSwitch.of("userPaySaveAddReSignContractEvent_GrayChannel")),
    /**
     * 接口下线 ------------ end ------------
     */
    /**
     * 协议签约新表是否进行空读校验
     */
    CONTRACT_NEW_TABLE_EMPTY_READING(CommonSwitch.of("contractNewTableEmptyReadingSwitch")),
    /**
     * 查询协议签约新表记录灰度开关-uid
     */
    CONTRACT_NEW_TABLE_QUERY_GRAY_UID(CommonSwitch.of("contractNewTableQueryGrayUid")),
    /**
     * 协议记录新表写入灰度开关
     */
    CONTRACT_NEW_TABLE_INSERT_UPDATE_GRAY_UID(CommonSwitch.of("contract_new_table_insert_update_gray_uid")),
    /**
     * 协议记录新表读取灰度开关-渠道
     */
    CONTRACT_NEW_TABLE_QUERY_GRAY_CHANNEL(CommonSwitch.of("contract_new_table_query_gray_channel")),
    /**
     * 历史数据同步过程中的开关，关闭后后续文件不进行同步
     */
    PAYMENT_CONTRACT_SYNC_SWITCH(CommonSwitch.of("payment_contract_sync_switch")),
    /**
     * 查询协议签约新表记录灰度开关-crad
     */
    CONTRACT_NEW_TABLE_QUERY_GRAY_CARD(CommonSwitch.of("contract_new_table_query_gray_card"))
    ;

    private IFunSwitch funSwitch;

    FunSwitchCode(IFunSwitch funSwitch) {
        this.funSwitch = funSwitch;
    }

    public IFunSwitch getSwitch() {
        return funSwitch;
    }
}
