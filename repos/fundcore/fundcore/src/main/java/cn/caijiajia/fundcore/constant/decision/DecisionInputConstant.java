package cn.caijiajia.fundcore.constant.decision;

/**
 * 输入项常量
 *
 * @Author wangjingyuan
 * @Date 2019-05-13 15:49
 * @Version 1.0
 **/
public abstract class DecisionInputConstant {

    public static final String CONTRACT_QUERY_STATUS = "contractQueryStatus";

    public static final String IS_ACCESS_FLAG = "isAccessFlag";

    public static final String CUST_EXIST_STATUS = "custInfoExistStatus";

    public static final String CUST_SUPPLY_STATUS = "custSupplyStatus";

    public static final String CUST_IMAGE_UPLOAD_STATUS = "custImageUploadStatus";

    public static final String CUST_LIMIT_ACTIVE_STATUS = "custLimitActiveStatus";

    public static final String ACCOUNT_ACTIVE_STATUS = "accountStatus";

    public static final String PRE_LEND_APPLY_STATUS = "preLendStatus";

    public static final String LEND_GARENTEE_APPLY_STATUS = "lendGarenteeApplyStatus";

    public static final String LEND_CONTRACT_SIGN_STATUS = "lendContractSignStatus";

    /**
     * 输入项-授信申请状态名称
     */
    public static final String FACT_CREDIT_APPLY_STATUS = "creditApplyStatus";

    /**
     * 输入项-授信检查状态名称
     */
    public static final String FACT_CREDIT_CHECK_STATUS = "creditCheckStatus";

    /**
     * 输入项-放款结果名称
     */
    public static final String FACT_LEND_STATUS = "lendStatus";

    /**
     * 输入项-可重试放款状态码
     */
    public static final String FACT_RETRY_LEND_APPLY_CODE = "retryLendApplyCode";

    /**
     * 输入项-放款结果更新名称
     */
    public static final String FACT_LEND_UPDATE_STATUS = "lendUpdateStatus";

    /**
     * 输入项-还款计划同步名称
     */
    public static final String FACT_STAGE_PLAN_UPDATE_STATUS = "stagePlanUpdateStatus";

    /**
     * 输入项-合同生成状态
     */
    public static final String FACT_CONTRACT_GEN_STATUS = "contractGenStatus";

    /**
     * 输入项-合同待上传
     */
    public static final String FACT_CONTRACT_TO_UPLOAD = "contractUploadTodo";

    /**
     * 输入项-继续取数
     */
    public static final String FACT_CONTINUE_OBTAIN_DATA = "continueObtainData";

    /**
     * 输入项-借款前置检查
     */
    public static final String FACT_PRE_LEND_CHECK_STATUS = "preLendCheckStatus";

    /**
     * 输入项-检查影像资料
     */
    public static final String FACT_CHECK_UPLOAD_DATA_RESULT = "checkUploadDataResult";

    /**
     * 输入项-检查影像资料待上传
     */
    public static final String FACT_CHECK_UPLOAD_DATA = "checkUploadData";

    /**
     * 输入项-影像资料待上传
     */
    public static final String FACT_LIVE_PHOTO_TO_UPLOAD = "livePhotoUploadTodo";

    /**
     * 输入项-还款状态-资方平台
     */
    public static final String FACT_REPAY_STATUS = "repayStatus";

    public static final String FACT_BANK_2_STATUS = "bank2Status";

    public static final String SEED_REPAY_ENTRNCE = "seedRepayEntranceStatus";
    /**
     * 输入项-绑卡检查
     */
    public static final String FACT_CHECK_BIND_CARD_RESULT = "checkBindCardResult";

    /**
     * 输入项-用户注册结果
     */
    public static final String FACT_CHECK_USER_REGISTER_DATA_RESULT = "checkUserRegisterResult";

    /**
     * 输入项-用户注册结果
     */
    public static final String USER_IDENTIFY_CHECK_RESULT = "userIdentifyCheckResult";

    /**
     * 输入项-文件待生成
     */
    public static final String FACT_CONTENT_TO_GEN = "contentToGen";

    /**
     * 输入项-esign信息待推送
     */
    public static final String FACT_ESIGN_TO_PUSH = "esignToPush";

    /**
     * 输入项-检查结清试算条件
     */
    public static final String FACT_CHECK_SETTLE_TRAIL = "checkSettleTrail";

    /**
     * 输入项-还款校验
     */
    public static final String FACT_REPAY_CHECK = "repayCheck";

    /**
     * 输入项-是否支持二次授信
     */
    public static final String SUPPORT_SECOND_CREDIT = "supportSecondCredit";

    /**
     * 输入项-试算金额校验
     */
    public static final String FACT_TRIAL_AMOUNT_CHECK = "repayTrialAmountCheck";
    /**
     * 输入项-客户信息维护状态
     */
    public static final String FACT_CUSTOMERINFO_MAINTAIN_STATUS = "customerInfoMaintainStatus";
    /**
     * 输入项-客户信息状态的安装
     */
    public static final String FACT_INFO_PUSH_STATUS = "infoPushStatus";


    public static final String PRE_FACT_INFO_PUSH_STATUS = "preInfoPushStatus";


    /**
     * 输入项-合同待传输
     */
    public static final String FILE_TRANSFER_TO_DO = "fileTransferToDo";

    /**
     * 输入项-是否需要授信：需要：SUCCESS，不需要：ALREADY_CREDIT
     * 目前使用场景：通用流程中区分，笔笔授信和单笔授信
     */
    public static final String NEED_CREDIT_APPLY = "needCreditApply";

    /**
     * 输入项-同步还款校验
     */
    public static final String FACT_SYNC_REPAY_CHECK = "syncRepayCheck";

    /**
     * 输入项-是否需要更新贷后数据
     */
    public static final String FACT_NEED_UPDATE_LOAN_STATUS = "needUpdateLoanStatus";

    /**
     * 分期代偿检查
     */
    public static final String PLAN_MARGIN_CHECK = "planMarginCheck";


    /**
     * 输入项-换卡检查
     */
    public static final String FACT_CHECK_NEED_CHANGE_CARD = "checkNeedChangeCard";

    public static final String INCOME_STATUS_EXEC = "incomeStatusExec";


    /**
     * 是否需要同步给核心已还款分期
     */
    public static final String FACT_NEED_SYNC_LOAN_STAGE = "needSyncLoanStage";

    /**
     * 是否需要解锁订单分期
     */
    public static final String FACT_UNLOCK_SYNC_LOAN_STAGE = "unlockSyncLoanStage";

    /**
     * 输入项-是否提现成功
     */
    public static final String FACT_WITHDRAW_SUCCESS = "withdrawSuccess";

    /**
     * 输入项-是否抹账成功
     */
    public static final String FACT_WIPEOUT_SUCCESS = "wipeOutSuccess";

    /**
     * 输入项-是否可抹账
     */
    public static final String FACT_CAN_WIPEOUT = "canWipeOut";

    /**
     * 输入项-是否有放款成功数据
     */
    public static final String FACT_HAVE_LEND_SUCCESS_DATA = "haveLendSuccessData";

    /**
     * 输入项-还款方式：线上or线下
     */
    public static final String FACT_REPAY_TYPE = "repayType";

    /**
     * 输入项-是否存在文件
     */
    public static final String FACT_EXIST_FILE = "existFile";

    /**
     * 资方回购是否成功标示
     */
    public static final String FACT_BUYBACK_STATUS = "buybackStatus";

    /**
     * 输入项-检查文件是否下载完成
     */
    public static final String FACT_FILE_DOWN_FINISH = "fileDownFinish";

    /**
     * 输入项-是否通知银行进行还款流程
     */
    public static final String FACT_IS_NOTIFY_BANK = "isNotifyBank";

    /**
     * 输入项-检查是否需要补件
     */
    public static final String FACT_CHECK_IS_SUPPLEMENT = "checkIsSupplement";

    /**
     * 输入项-补件结果
     */
    public static final String FACT_SUPPLEMENT_STATUS = "supplementStatus";

    /**
     * 用户核身检查
     */
    public static final String USER_IDENTIFY_CHECK = "c_identify_check_result";

    /**
     * 输入项-资方创建放款订单结果
     */
    public static final String FACT_FUND_CREATE_ORDER_STATUS = "c_fundCreateOrderStatus";
    /**
     * 营业执照
     */
    public static final String BUSINESS_LICENCE_TO_UPLOAD = "busLicUploadTodo";

    /**
     * 输入项-是否需要增验联系人
     */
    public static final String FACT_IS_VALID_CONTACT = "checkIsValidContact";

    /**
     * 输入项-协议号同步
     */
    public static final String FACT_CONTRACT_NO_SYNC = "contractNoSync";

    /**
     * 输入项-影像文件维护通知
     */
    public static final String FACT_CONTRACT_NOTIFY = "contractNotify";

    public static final String FACT_SETTLE_CERT_CHECK = "checkSettleCert";

    /**
     * 输入项-直接结束业务流
     */
    public static final String FACT_DIRECT_FINISH = "directFinish";

    /**
     * 输入项-授信失败是否上传协议
     */
    public static final String FACT_CF_NEED_UPLOAD_CONTRACT = "cfNeedUploadContract";

    /**
     * 输入项-还款是否需资方发送验证码
     */
    public static final String FACT_CHECK_REPAY_NEED_SEND_SMS = "checkRepayNeedSendSms";

    /**
     * 输入项-检查是否还款绑卡
     */
    public static final String FACT_CHECK_REPAY_BIND_CARD = "checkRepayBindCard";

    /**
     * 输入项-检查是否需要试算
     */
    public static final String FACT_NEED_REPAY_TRIAL = "needRepayTrial";

    /**
     * 输入项-还款通道区分标识
     */
    public static final String REPAY_NOTIFY_CHANNEL = "repayNotifyChannel";

    /**
     * 输入项-检查是否通知
     */
    public static final String FACT_NEED_REPAY_NOTIFY = "needRepayNotify";

    /**
     * 输入项-第三方放款结果
     */
    public static final String THIRD_PART_LEND_RESULT = "thirdPartLendResult";

    /**
     * 输入项-放款流程校验区分标识
     */
    public static final String LEND_FLOW_VALID = "lendFlowValid";

    /**
     * 输入项-授信前资料上传标记
     */
    public static final String CREDIT_BEFORE_UPLOAD_INFO_FLAG = "creditBeforeUploadInfoFlag";

    /**
     * 输入项-授信后资料上传标记
     */
    public static final String CREDIT_AFTER_UPLOAD_INFO_FLAG = "creditAfterUploadInfoFlag";

    /**
     * 输入项-放款前资料上传标记
     */
    public static final String LEND_BEFORE_UPLOAD_INFO_FLAG = "lendBeforeUploadInfoFlag";

    /**
     * 输入项-放款后资料上传标记
     */
    public static final String LEND_AFTER_UPLOAD_INFO_FLAG = "lendAfterUploadInfoFlag";

    /**
     * 输入项-是否需要补件
     */
    public static final String NEED_SUPPLEMENT = "needSupplement";

    /**
     * 输入项-资料上传类型
     */
    public static final String UPLOAD_TRANSFER_TYPE = "uploadTransferType";

    /**
     * 资金标准化-影像活体上传输入项
     */
    public static final String ID_IMAGE_NEED_FOR_UPLOAD = "idImageNeedForUpload";


    /**
     * 资金标准化-协议传输方式
     */
    public static final String CONTRACT_TRANSFER_TYPE = "contractTransferType";

    /**
     * 资金标准化-营业执照上传输入项
     */
    public static final String LICENSE_IMAGE_NEED_FOR_UPLOAD = "licenseImageNeedForUpload";

    /**
     * 资金标准化-进件文件生成url
     */
    public static final String APPLY_FILE_GENERATE_URL = "applyFileGenerateUrl";

    /**
     * 资金标准化-协议上传输入项
     */
    public static final String CONTRACT_INFO_NEED_FOR_UPLOAD = "contractInfoNeedForUpload";

    /**
     * 资金标准化-客户资料上传输入项
     */
    public static final String CUSTOM_INFO_NEED_FOR_UPLOAD = "customInfoNeedForUpload";

    /**
     * 上送分期计划给资方
     */
    public static final String PUSH_LEND_REPAY_PLAN_TO_FUND = "pushLendRepayPlanToFundFlag";

    /**
     * 分期计划回灌来源资方
     */
    public static final String RECHARGE_LEND_REPAY_PLAN_SOURCE = "rechargeLendRepayPlanSource";

    /**
     * 是否需要重新调用try 绑卡
     */
    public static final String FACT_FUND_STANDARD_RE_TRY_BIND_CARD = "fundStandardReTryBindCard";
    /**
     * 是否支持绑卡
     */
    public static final String FACT_FUND_STANDARD_SUPPORT_BIND_CARD_FLAG = "fundStandardSupportBindCardFlag";
    /**
     * 是否等待绑卡结果回调
     */
    public static final String FACT_FUND_STANDARD_WATING_BIND_CARD_NOTIFY = "fundStandardWatingBindCardNotify";

    /**
     * 回调校验结果
     */
    public static final String FACT_FUND_STANDARD_NOTIFY_CHECK_RESULT = "fundStandardNotifyCheckResult";

    /**
     * 需要更换还款卡标记
     */
    public static final String FACT_NEED_CHANGE_REPAY_CARD_FLAG = "fundStandardNeedChangeRepayCardFlag";

    /**
     * 批扣是否拉取还款计划
     */
    public static final String FACT_FUND_STANDARD_BATCH_REPAY_PLAN = "batchDeductionPullFundRepaPlanFlag";
    /**
     * 需要调用策略标记
     */
    public static final String FACT_NEED_CALL_STRATEGY_FLAG = "fundStandardNeedCallStrategyFlag";


    public static final String FUNDSTANDARD_LEND_PERSONALIZED_STATUS = "fundStandardLendPersonalizedStatus";

    /**
     * 是否可调用绑卡
     */
    public static final String FACT_USER_ABLE_TRY_BIND_CARD = "userAbleTryBindCard";
    /**
     * 输入项-检查是否借款绑卡
     */
    public static final String FACT_CHECK_LEND_BIND_CARD = "checkLendBindCard";
    /**
     * 输入项-授信前个性化流程处理结果状态
     */
    public static final String FUND_STANDARD_CREDIT_BEFORE_PERSONALIZED_STATUS = "fundStandardCreditBeforePersonalizedStatus";


    /**
     * 输入项-是否是走的标准的业务流
     */
    public static final String FACT_CHECK_IS_FUND_STANDARD = "checkIsFundStandard";

    /**
     * 输入项-是否为重建订单流程
     */
    public static final String FACT_IS_ULTRA_ORDER_FIX_PROCESS = "isUltraOrderFixProcess";

    /**
     * 输入项-检查文件上传是否失败
     */
    public static final String FACT_CHECK_FILE_UPLOAD_STATUS = "fundStandardCheckUploadFileStatus";

    /**
     * 输入项-检查文件上传是否失败
     */
    public static final String FACT_FUND_STANDARD_REPAY_SUC_SYNC_PLAN = "fundStandardRepaySucSyncPlan";

    /**
     * 输入项-是否推送还款请求
     */
    public static final String FACT_FUND_STANDARD_NO_SEND_REPAY_REQUEST_FLAG = "fundStandardNoSendRepayRequestFlag";

    /**
     * 输入项-放款取消结果名称
     */
    public static final String FACT_LEND_CANCEL_STATUS = "lendCancelStatus";

    /**
     * 输入项-检查文件是否需要转移
     */
    public static final String FACT_CHECK_FILE_NEED_MERGE_TRANSFER = "fundStandardCheckFileNeedMergeTransfer";

    /**
     * 输入项-放款前公共校验逻辑
     */
    public static final String FACT_CHECK_FUND_STANDARD_LEND_BEFORE_COMMON = "fundStandardLendBeforeCommonCheck";

    /**
     * 输入项-通用数据校验 fact
     */
    public static final String FACT_CHECK_DATA_COMMON = "fundStandardCheckData";

    /**
     * 输入项-通用数据校验 fact
     */
    public static final String FACT_FLOW_PHASE_COMMON = "fundStandardFlowPhase";

    /**
     * 资方放款申请的结果
     */
    public static final String FACT_CHECK_FUND_STANDARD_LEND_APPLY_RESULT_CODE = "fundStandardLendApplyResultCode";

    /**
     * 输入项-放款前刷新授信额度 fact
     */
    public static final String CREDIT_LIMIT_REFRESH_BEFORE_LEND = "creditLimitRefreshBeforeLend";


    /**
     * 联合建模 授信准入状态
     */
    public static final String CREDIT_PORTRAIT_STATUS = "creditPortraitStatus";


    /**
     * 联合建模 可重试申请状态码
     */
    public static final String RETRY_PORTRAIT_APPLY_CODE = "retryPortraitApplyCode";

    /**
     * 授信 可重新申请code
     */
    public static final String RETRY_CREDIT_APPLY_CODE = "retryCreditApplyCode";

    /**
     * 输入项-向资方同步还款计划后需要查询结果
     */
    public static final String FACT_NEED_SYN_PLAN_TO_FUND_QUERY = "needSynPlanToFundQuery";

    /**
     * 输入项-向资方同步还款计划同步结果
     */
    public static final String FACT_SYN_PLAN_TO_FUND_RESULT = "synPlanToFundResult";

    /**
     * 输入项-向资方同步协议号后需要查询结果
     */
    public static final String FACT_NEED_QUERY_SYNC_CONTRACT_NO_RESULT = "needQuerySyncContractNoResult";

    /**
     * 输入项-信息流入账向资方同步减免信息
     */
    public static final String FACT_NEED_DERATE_SYNC = "needDerateSync";

    /**
     * 输入项-信息流入账向资方同步减免信息后，结果查询
     */
    public static final String FACT_NEED_DERATE_SYNC_QUERY = "needDerateSyncQuery";

    /**
     * 输入项-信息流入账向资方同步减免信息后，查询结果
     */
    public static final String FACT_DERATE_SYNC_RESULT = "derateSyncResult";

    /**
     * 输入项-还款信息流入账成功后，执行异步操作
     */
    public static final String FACT_SYN_AFTER_REPAY_NOTIFY_SUCCESS = "synAfterRepayNotifySuccess";

    /**
     * 是否走标准协议上传流程
     */
    public static final String FACT_STANDARD_UPLOAD_INFO_FLAG = "standardUploadInfoFlag";

    /**
     * 输入项-还款协议号同步前，执行还款卡变更操作
     */
    public static final String FACT_CHANGE_REPAY_CARD_BEFORE_CONTRACT_NO_SYNC = "changeRepayCardBeforeContractNoSync";

    /**
     * 输入项-还款流程调用payment扣款
     */
    public static final String FACT_NEED_PAYMENT_DEDUCT = "needPaymentDeduct";

    /**
     * 输入项-还款Payment扣款成功后执行个性流程
     */
    public static final String FACT_DO_AFTER_PAYMENT_SUCCESS = "doAfterPaymentSuccess";

    /**
     * 是否联合贷
     */
    public static final String FACT_IS_JOINT_LOAN = "isJointLoan";

    /**
     * 授信时需要上传协议
     */
    public static final String CREDIT_NEED_TO_UPLOAD_ESIGN = "creditNeedToUploadEsign";

    /**
     * 输入项-是否需要文件传输通知查询
     */
    public static final String FACT_NEED_FILE_TRANSFER_NOTIFY_QUERY = "needFileTransferNotifyQuery";
    public static final String FACT_NEED_FILE_TRANSFER_NOTIFY = "needSendFundUploadResult";

    public static final String FACT_NEED_SYN_PLAN_FROM_FUND = "needSynPlanFromFund";

    public static final String FACT_DEBT_REPAY = "debtRepay";

    public static final String FACT_NEED_PETTY_LOAN = "needPettyLoan";
    public static final String FACT_IS_NEW_FLOW= "isNewFlow";
    public static final String FACT_IS_FIRST_CREDIT= "isFirstCredit";
    public static final String FACT_IS_CREATE_APPLY_NO= "isCreateApplyNo";
    public static final String CREDIT_TYPE= "creditType";
    public static final String CREDIT_SCENE= "creditScene";
    public static final String BIZ_SUPPORT = "bizSupport";
    public static final String FILE_SCENE = "fileScene";

    /**
     * 放款试算结果
     */
    public static final String LEND_TRIAL_RESULT = "lendTrialResult";

    /**
     * 手机号
     */
    public static final String PHONE_NO = "phoneNo";


// ===联合贷输入项 begin===
    /**
     * 联合贷配置校验结果
     */
    public static final String JOINT_LOAN_CHECK_RESULT = "jointLoanCheckResult";

    /**
     * 联合贷资金授信规则
     */
    public static final String JOINT_LOAN_FUND_CREDIT_RULES = "jointLoanFundCreditRules";

    /**
     * 联合贷小贷授信结果
     */
    public static final String JOINT_LOAN_XD_CREDIT_RESULT = "jointLoanXdCreditResult";

    /**
     * 联合贷资方放款结果
     */
    public static final String JOINT_LOAN_FUND_LEND_RESULT = "jointLoanFundLendResult";

    /**
     * 联合贷小贷放款结果
     */
    public static final String JOINT_LOAN_XD_LEND_RESULT = "jointLoanXdLendResult";

    public static final String JOINT_LOAN_XD_LEND_RESULT_NEED_QUERY = "needLendResultQuery";

    public static final String JOINT_LOAN_XD_REPAY_RESULT_NEED_QUERY = "needRepayResultQuery";

    /**
     * 输入项-授信失败后是否需要变更状态
     */
    public static final String CREDIT_CHECK_FAILED_NEED_CHANGE_CREDIT_STATUS = "creditCheckFailedNeedChangeCreditStatus";

    // ===联合贷输入项 end===
}

