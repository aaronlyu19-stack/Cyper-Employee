package cn.caijiajia.fundcore.constant.flowtrace;

/**
 * @desc ：神灯 埋点常量定义
 * @auth ：majc
 * @date ：2023/3/21
 **/
public final class DynamicFlowTraceConstant {

    /**
     * 放款-开始
     */
    public static final String LEND_FIRST = "00001";
    /**
     * 放款-授信检查
     */
    public static final String LEND_CHECK = "00002";
//    /**
//     * 放款-执行借款授信
//     */
//    public static final String LEND_CREDIT_HAND = "00003";
//    /**
//     * 放款-授信开始
//     */
//    public static final String LEND_CREDIT_START = "00004";
    /**
     * 放款-生成资方协议 授信前
     */
    public static final String LEND_CONTRACT = "00005";
    /**
     * 放款-上传资料 授信前
     */
    public static final String LEND_UPLOAD = "00006";
//    /**
//     * 放款-生成资方协议 授信后
//     */
//    public static final String LEND_CA_CONTRACT = "00020";
//    /**
//     * 放款-上传资料  授信后
//     */
//    public static final String LEND_CA_UPLOAD = "00021";
//    /**
//     * 放款-生成资方协议 放款前
//     */
//    public static final String LEND_LB_CONTRACT = "00022";
//    /**
//     * 放款-上传资料  放款前
//     */
//    public static final String LEND_LB_UPLOAD = "00023";
//    /**
//     * 放款-生成资方协议  放款后
//     */
//    public static final String LEND_LA_CONTRACT = "00025";
//    /**
//     * 放款-上传资料 放款后
//     */
//    public static final String LEND_LA_UPLOAD = "00026";
    /**
     * 放款-黑暗期
     */
    public static final String LEND_DARK = "00007";
    /**
     * 放款-授信-申请
     */
    public static final String LEND_CREDIT_APPLY = "00008";
    /**
     * 放款-授信-查询
     */
    public static final String LEND_CREDIT_QUERY = "00009";
    /**
     * 放款-授信-失败
     */
    public static final String LEND_CREDIT_FAIL = "00027";
//    /**
//     * 放款- 执行放款
//     */
//    public static final String LEND_HAND = "00011";
//    /**
//     * 放款-放款开始
//     */
//    public static final String LEND_START = "00012";
    /**
     * 放款-放款申请
     */
    public static final String LEND_APPLY = "00016";
    /**
     * 放款-放款查询
     */
    public static final String LEND_QUERY = "00017";
    /**
     * 放款-查询还款计划
     */
    public static final String LEND_SYNC_PLAN = "00018";

//    /**
//     * 放款-放款-黑暗期
//     */
//    public static final String LEND_DARK = "00024";

    /**
     * 放款-协议查询
     */
    public static final String QUERY_AGREEMENT = "02001";

    /**
     * 放款-放款审批申请
     */
    public static final String LEND_APPROVE_APPLY = "02002";


    /**
     * 放款-放款审批查询
     */
    public static final String LEND_APPROVE_QUERY = "02003";

    /**
     * 放款-授信取数分析
     */
    public static final String LEND_CREDIT_FETCH = "01001";


    /**
     * 还款-检查资方还款规则
     */
    public static final String REPAY_CHECK_RULE = "11607";

    /**
     * 还款-检查资方规则异常
     */
    public static final String REPAY_CHECK_RULE_ERROR = "11608";

    /**
     * 还款-申请资方扣款
     */
    public static final String REPAY_FUND_DEDUCT = "11708";

    /**
     * 还款-查询资方扣款结果
     */
    public static final String REPAY_FUND_DEDUCT_RESULT = "11709";

    /**
     * 还款- 还款分账明细查询
     */
    public static final String REPAY_FUND_REPAY_TRIAL = "11804";

    /**
     * 还款- 通知资方入账
     */
    public static final String REPAY_INCOME_FUND = "11805";
}
