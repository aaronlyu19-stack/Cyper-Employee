package cn.caijiajia.fundcore.constant;

import com.aliyun.openservices.shade.com.google.common.collect.Lists;

import java.util.List;

/**
 * @Author wangjingyuan
 * @Date 2019-06-21 13:14
 * @Version 1.0
 **/
public abstract class CommonConstant {

    /**
     * gw配置key连接符
     */
    public static final String KEY_JOIN = "_";

    public static final String LINE_SEPERATOR = System.getProperty("line.separator");

    /**
     * 传输流水ID
     */
    public static final String FILE_TRANSFER_SERIAL = "bizSerial";

    /**
     * 身份证背面文件名称
     */
    public static final String ID_CARD_BACK_FILE_NAME = "backFileName";

    /**
     * 身份证背面文件路径
     */
    public static final String ID_CARD_BACK_FILE_PATH = "backFilePath";

    /**
     * 身份证正面文件名称
     */
    public static final String ID_CARD_FRONT_FILE_NAME = "frontFileName";

    /**
     * 身份证正面文件路径
     */
    public static final String ID_CARD_FRONT_FILE_PATH = "frontFilePath";

    /**
     * 活体照片文件名称
     */
    public static final String LIVE_PHOTO_FILE_NAME = "livePhotoFileName";

    /**
     * 活体照片文件路径
     */
    public static final String LIVE_PHOTO_FILE_PATH = "livePhotoFilePath";

    /**
     * 标识FUNDCORE
     */
    public static final String FUND_CORE = "fundcore";

    /**
     * 成功的默认返回
     */
    public static final String SUCCESS_RESP = "{\"msg\":\"success\",\"code\":200}";

    /**
     * 失败的默认返回
     */
    public static final String FAIL_RESP = "{\"msg\":\"失败\",\"code\":400}";

    /**
     * 回调标识业务类型信息
     */
    public static final String FUNDCORE_BIZ_TYPE = "fundcoreBizType";

    /**
     * 空集合
     */
    public static final List EMPTY_LIST = Lists.newArrayList();

    /**
     * 终态
     */
    public static final List<String> TERMINAL_STATUS = Lists.newArrayList("SUCCESS", "FAILED", "FAIL", "LENDING", "DENIED");

    public static final String READ_FILE = "readFile";


    public static final String RESULT = "result";
    public static final String TRANS_SERIAL = "transSerial";
    public static final String THIRD_INFO = "thirdInfo";
    public static final String MERCH_SERIAL = "merchSerial";
    public static final String BANK_STAGE_ORDER_BO = "bankStageOrderBo";

    /**
     * 还款时间
     */
    public static final String REPAY_TIME = "repayTime";

    /**
     * 中原分润批扣状态
     */
    public static final String ORDER_IS_REPAYING = "01";

    /**
     * 还款计划来源于信贷核心
     */
    public static final String REPAY_SYNC_LOANCORE = "LOANCORE";

    /**
     * 还款计划来源于资方
     */
    public static final String REPAY_SYNC_BANK = "BANK";

    /**
     * 统一取数dataJson字段中，身份证正面的key(魔方输入项返回的证明key错了，所以还是保持原key)
     */
    public static final String DATA_JSON_ID_CARD_FRONT_KEY = "idCardFont";

    /**
     * 统一取数dataJson字段中，身份证正面的key
     */
    public static final String DATA_JSON_ID_CARD_BACK_KEY = "idCardBack";

    /**
     * 统一取数dataJson字段中，身份证正面的key
     */
    public static final String DATA_JSON_LIVE_PHOTOT1_KEY = "livePhoto1";

    /**
     * 活体第二张
     */
    public static final String DATA_JSON_LIVE_PHOTOT2_KEY = "livePhoto2";

    /**
     * 活体第三张
     */
    public static final String DATA_JSON_LIVE_PHOTOT3_KEY = "livePhoto3";

    /**
     * 活体第四张
     */
    public static final String DATA_JSON_LIVE_PHOTOT4_KEY = "livePhoto4";

    /**
     * 文件传输类型-身份证正面
     */
    public static final String TRANSFER_FILE_TYPE_ID_CARD_FRONT = "ID_CARD_FRONT";

    /**
     * 文件传输类型-身份证反面
     */
    public static final String TRANSFER_FILE_TYPE_ID_CARD_BACK = "ID_CARD_BACK";

    /**
     * 文件传输类型-活体
     */
    public static final String TRANSFER_FILE_TYPE_LIVE_PHOTO = "LIVE_PHOTO";

    /**
     * 文件传输类型-协议
     */
    public static final String TRANSFER_FILE_TYPE_CONTRACT = "CONTRACT";

    /**
     * 文件传输类型-营业执照
     */
    public static final String TRANSFER_FILE_TYPE_LICENSE_IMAGE = "LICENSE_IMAGE";

    /**
     * 邮件发送Exchange
     */
    public static final String PAUSED_ORDER_EMAIL_SEND_EXCHANGE = "fundcore_stoporder_notice";

    /**
     * 身份证
     */
    public static final String IDENTITY_CARD = "IDENTITY_CARD";

    /**
     * 已绑卡信息返回成功代码
     */
    public static final int QUERY_BIND_CARD_SUCCESS_CODE = 200;

    /**
     * 已绑卡信息返回成功信息
     */
    public static final String QUERY_BIND_CARD_SUCCESS_MSG = "查询已绑卡信息成功";

    /**
     * prelend前置校验key
     */
    public static final String PRE_LEND_BEFORE_CHECK = "preLendBeforeCheck";

    /**
     * 放款前刷新授信额度
     */
    public static final String CREDIT_LIMIT_REFRESH_BEFORE_LEND = "creditLimitRefreshBeforeLend";

    /**
     * 放款后刷新授信额度
     */
    public static final String CREDIT_LIMIT_REFRESH_AFTER_LEND = "creditLimitRefreshAfterLend";

    /**
     * 授信后刷新授信额度
     */
    public static final String CREDIT_LIMIT_REFRESH_AFTER_CREDIT = "creditLimitRefreshAfterCredit";

    /**
     * 还款计划同步至资方后需要查询结果
     */
    public static final String NEED_SYN_PLAN_TO_FUND_QUERY = "needSynPlanToFundQuery";


    /**
     * 还款同步协议号需要查询结果
     */
    public static final String NEED_QUERY_SYNC_CONTRACT_NO_RESULT = "needQuerySyncContractNoResult";

    /**
     * 信息流入账向资方同步减免信息
     */
    public static final String NEED_DERATE_SYNC = "needDerateSync";

    /**
     * 还款信息流入账成功后，执行异步操作
     */
    public static final String SYN_AFTER_REPAY_NOTIFY_SUCCESS = "synAfterRepayNotifySuccess";


    /**
     * 还款协议号同步前变更还款卡
     */
    public static final String CHANGE_REPAY_CARD_BEFORE_CONTRACT_NO_SYNC = "changeRepayCardBeforeContractNoSync";

    /**
     * 业务流暂停时间配置
     */
    public static final String BUSINESS_PAUSED_REDIS_KEY = "bizflow:paused:%s:%s";

    /**
     * 还款申请动码hold单key
     */
    public static final String REPAY_VCODE_HOLD_KEY = "repayApply:hold:%s:%s";

    /**
     * 业务流执行时间
     */
    public static final String PROCESS_HANDLED_TIME = "%s_times";


    /**
     * 绑卡默认成功
     * 即不做处理，直接返回成功
     */
    public static final String BIND_CARD_DEFAULT_SUCCESS = "bindCardDefaultSuccess";

    /**
     * 绑卡申请前先查询资方已绑卡列表，若当前待绑卡号已在列表中则跳过绑卡流程直接返回成功
     */
    public static final String CHECK_BOUND_BEFORE_BIND = "checkBoundBeforeBind";

    /**
     *放款卡需等于还款卡
     */
    public static final String LEND_CARD_IS_REPAY_CARD = "lendCardIsRepayCard";

    /**
     *放款需传影像件信息
     */
    public static final String LEND_NEED_UPLOAD_PIC_IO = "lendNeedUploadPicIo";

    /**
     * 原入账流水号
     */
    public static final String INCOME_ORIGIN_BIZ_SERIAL = "oriIncomeBizSerial";

    /**
     * 放款同步协议号不阻塞流程
     */
    public static final String LEND_CONTRACT_NO_NOT_BLOCK ="lendContractNoNotBlock";

    /**
     * 放款前校验保费切割点配置
     */
    public static final String GUARANTEE_FEE_POINTCUT_CHECK ="guaranteeFeePointcutCheck";

    /**
     * 调用commonRepayTrial的资方配置
     */
    public static final String COMMON_REPAY_TRIAL_BANK = "commonRepayTrialBank";

    /**
     * 西藏信托需上传南航资本资金包
     */
    public static final String XZTRUSTV2_NEED_UPLOAD_NHZZ = "xztrustv2_need_upload_nhzz";

    /**
     * 西藏信托需上传代偿信息资金包
     */
    public static final String XZTRUSTV2_NEED_UPLOAD_COMPENSATION = "xztrustv2_need_upload_compensation";

    /**
     * 西藏信托还款文件补传模式
     */
    public static final String XZTRUSTV2_REPAY_FILE_REUPLOAD = "xztrustv2_repay_file_reupload";

    /**
     * 是否浮动利率资方
     */
    public static final String IS_VARIABLE_INTEREST_RATE_BANKS = "isVariableInterestRateBanks";

    /**
     * 是否浮动利率资方返回明细落表
     */
    public static final String IS_VARIABLE_INTEREST_RATE_BANKS_SAVE = "isVariableInterestRateBanksSave";

    /**
     * 保费切割点取资方返回利率的资金包
     */
    public static final String POINT_EQUALS_FUND_INTEREST_RATE = "pointEqualsFundInterestRate";

    /**
     * 是否客账保费要更新到还款计划中
     */
    public static final String GUARANTEE_FEE_SAVE_STAGE_PlAN = "guaranteeFeeSaveStagePlan";

    /**
     * 是否客账保费只要更新到还款计划中
     */
    public static final String ONLY_GUARANTEE_FEE_SAVE_STAGE_PlAN = "onlyGuaranteeFeeSaveStagePlan";

    /**
     * 代偿后还款不走试算的资方
     */
    public static final String NO_COMPENSATION_REPAY_TRIAL_FUND = "noCompensationRepayTrialFund";

    /**
     * 无需同步客账保费的资金包
     */
    public static final String GUARANTEE_FEE_NO_SAVE_STAGE_PlAN_ASSET_ID = "guaranteeFeeNoSaveStagePlanAssetID";

    /**
     * 浮动资方名称
     */
    public static final String VARIABLE_INTEREST_BANK_CODE = "variableInterestBankCode";

    /**
     * 浮动资方名称
     */
    public static final String VARIABLE_INTEREST_BANK_NAME = "variableInterestBankName";

    /**
     * 综合资金成本
     */
    public static final String COMPREHENSIVE_CAPITAL_COST = "comprehensiveCapitalCost";

    /**
     * 资方联合贷(放款方为多个外部资方)
     */
    public static final String FUND_UNION_FLAG = "fundUnionFlag";

    /**
     * 还款计划担保费纯回灌
     */
    public static final String IS_WARRANTY_FEE_PURE_RECHARGE = "isWarrantyFeePureRecharge";

    /**
     * 调额流程需要调用账户信息查询接口的资方配置
     */
    public static final String LIMIT_ADJUST_NEED_QUERY_ACCOUNT = "limitAdjustNeedQueryAccount";

    /**
     * 在贷订单校验
     */
    public static final String CHECK_NO_PAYOFF_ORDER_FUND = "check_nopayoff_order_fund";

    /**
     * 还款阶段不通过接口同步协议号
     */
    public static final String REPAY_NOT_SYNC_CONTRACT_NO = "notSyncRepayContractNo";

    /**
     * 同步协议号再走变更还款卡流程
     */
    public static final String SYNC_CONTRACT_NO_AND_CHANGE_REPAY_CARD = "syncContractNoAndChangeRepayCard";

    /**
     * 对客利率落值限定
     */
    public static final String ANNUALFEERATE_LIMIT = "annualFeeRate_limit";

    /**
     * 对账落资方服务非
     */
    public static final String FUND_SERVICE_FEE_SAVE = "fundServiceFeeSave";

    /**
     * 获取数据超时参数键，用于从配置中心获取超时时间
     */
    public static final String OBTAIN_TIME_OUT_KEY = "OBTAIN_KEY_TIMEOUT_MILLIS";

}
