package cn.caijiajia.paymentengine.common.constant;

/**
 * 业务流埋点常量
 *
 * @version 1.0.0
 * @date 2021/09/26
 */
public class CommonConst {

    /**
     * 日志埋点bizKey
     * http://gitlab.caijj.net/yanfayibu/server-trade/tradecommon/-/tree/master/trade-logmonitor
     */
    public static final String PAYMENT_ENGINE = "paymentengine";
    public static final String BIZ_CONTROL_SERIAL = "bizControlSerial";
    public static final String LOAN_LIFE_TOKEN = "loanLifeToken";
    public static final String NEED_FUND_RELATION = "needFundRelation";

    public static final String DEFAULT = "DEFAULT";
    public static final String SUCCESS = "SUCCESS";
    public static final String FAILED = "FAILED";

    //资产属性
    public static final String LIGHT_ASSET = "lightAsset";
    //合作模式
    public static final String HEAVY_ASSET_SHARE_BENEFIT = "HEAVY_ASSET_SHARE_BENEFIT";



    public static final String R_C = "channel";
    public static final String APP_MARKET = "appMarket";
    public static final String IV = "iv";
    public static final String OPERATION_SYSTEM = "operationSystem";


    /**
     * 通用分隔符
     */
    public static final String CHAR_SEPARATOR_BAR = "-";
    public static final String CHAR_UNDERLINE_BAR = "_";


    public static final Integer PAYMWNT_SUCCESS_HB_CODE = 106000000;

    public static final String HB = "HB";
    public static final String BT = "BT";
    public static final String ACCEPT = "accept";
    public static final String TRANS_TYPE = "transType";


    /**
     * 重新捞回标记，仅记在card_trans表中扩展域。
     * 确认绑卡流程在渠道验证成功后处理异常需要捞回。
     * waiting-待捞回
     * reBacked-已捞回
     */
    public static final String REBACK_FLAG = "reBackFlag";
    public static final String WAITING = "waiting";
    public static final String REBACKED = "reBacked";

    public static final String AMOUNT = "amount";

    public static final String SIGN_CONTRACT = "SIGN_CONTRACT";


    public static final String BIZFLOW_END_FLAG = "bizFlowEnd";


    //Redis 缓存 Key 值
    public static final String REDIS_KEY_DEFAULT_M_BANK_BASE_INFO_META_DATE = "default_m_bank_base_info_meta_data";


    //confirm绑卡接口灰度key
    public static final String USE_NEW_SUB_FLOW = "useNewSubFlow";
    //绑卡验证是否结束标识，即绑卡确认流程是同步执行子流程还是异步执行决策标识
    public static final String FINISHED_VERIFY = "finishedVerify";



    //生成协议场景key，OR 双写，用于灰度配置
    //同用绑卡流程
    public static final String COMMON_BAND_CARD = "COMMON_BAND_CARD";
    //一键绑卡流程
    public static final String ONECLICK_BAND_CARD = "ONECLICK_BAND_CARD";
    //无码绑卡流程
    public static final String NO_CODE_BAND_CARD = "NO_CODE_BAND_CARD";

    //查询资方卡,设置绑定关系双写
    public static final String BANK_QUERY_RELATION_CARD = "BANK_QUERY_RELATION_CARD";
    //默认卡增删双写
    public static final String DEFAULT_RELATION_CARD = "DEFAULT_RELATION_CARD";




    //灰度客户中心流程标识
    public static final String GRAY_CUSTOMERCENTER = "grayCustomercenter";

    public static final String OPEN_GRAY_CC = "open";
    public static final String PERSONAS_GRAY_CC = "personas";
    public static final String GET_CARD_BIN_GRAY_CC = "getCardBin";//固定open
    public static final String GET_CARD_BY_CARD_NO_GRAY_CC = "getCardByCardNo";
    public static final String GET_USER_REAL_INFO_GRAY_CC = "getUserRealInfoByUid";
    public static final String GET_CARD_BY_ID_GRAY_CC = "getCardByCardId";
    public static final String GET_CARD_LIST_GRAY_CC = "getCardList";
    public static final String GET_DEFAULT_CARD_LIST_GRAY_CC = "getDefaultCardList";
    public static final String GET_CARD_INFO_LIST_GRAY_CC = "getCardInfoList";




    public static final String PAYMENTENGINE_CARD_CONTRACT_ERROR = "paymentengine_card_contract_error";



    //解绑卡流程，条件key值
    public static final String UN_BIND_CARD_STATUS = "unBindStatus";

}
