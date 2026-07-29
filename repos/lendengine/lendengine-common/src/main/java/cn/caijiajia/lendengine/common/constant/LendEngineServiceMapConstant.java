package cn.caijiajia.lendengine.common.constant;


/**
 * 借款节点枚举
 *
 * @author liuhao
 */
public class LendEngineServiceMapConstant {


    /**
     * common constant
     */
    public static final String QUIT = "QUIT";
    public static final String VALID = "VALID";

    public static final String BIZ_FLOW_BIZ_SERIAL = "bizflowBizSerial";
    /**
     * 获取重资产额度
     */
    public static final String LENDENGINE_HEAVY_ACCOUNT = "00001";

    /**
     * 执行风险阻断策略-重
     */
    public static final String LENDENGINE_HEAVY_RISKBLOCK = "00002";

    /**
     * 执行借款方案
     */
    public static final String LENDENGINE_LOAN_STRATEGY = "00003";

    /**
     * 执行资方路由策略-重
     */
    public static final String LENDENGINE_HEAVY_ROUTE_STRATEGY = "00004";


    /**
     * 获取轻资产额度
     */
    public static final String LENDENGINE_LIGHT_ACCOUNT = "00005";

    /**
     * 执行风险阻断策略-轻
     */
    public static final String LENDENGINE_LIGHT_RISKBLOCK = "00006";

    /**
     * 执行资方路由策略-轻
     */
    public static final String LENDENGINE_LIGHT_ROUTE_STRATEGY = "00007";

    /**
     * 执行轻资产预借款路由策略
     */
    public static final String LENDENGINE_LIGHT_PRELOAN_ROUTE_STRATEGY = "00008";


    /**
     * 执行重资产白名单策略
     */
    public static final String LENDENGINE_HEAVY_BLACK_STRATEGY = "00060";

    /**
     * 获取资方头寸
     */
    public static final String LENDENGINE_FUND_TC = "00011";

    /**
     * 执行准入策略
     */
    public static final String LENDENGINE_SP_STRATEGY = "00012";

    /**
     * 执行借款方案
     */
    public static final String LENDENGINE_EXCUTE_LOAN_PLAN = "00003";

    /**
     * 执行撮合
     */
    public static final String LENDENGINE_LEND_MATCH = "00014";

    /**
     * 执行降级
     */
    public static final String LENDENGINE_DOWNGRADING = "00015";

    /**
     * 执行排序策略
     */
    public static final String LENDENGINE_SORT_STRATEGY = "00016";

    /**
     * 执行资方路由策略-重-第二步
     */
    public static final String LENDENGINE_TRIAL_SCHEME_HEAVY_ROUTE_STRATEGY = "00051";

    /**
     * 执行重转轻策略
     */
    public static final String LENDENGINE_HEAVY_TO_LIGHT_STRATEGY = "00018";


    /**
     * 重转轻试算失败-中断
     */
    public static final String LENDENGINE_HEAVY_TO_LIGHT_QUIT = "00054";

    /**
     * 试算环节-算费
     */
    public static final String LENDENGINE_HEAVY_LEND_SCHEMA_FEE_CALC = "00009";

    /**
     * 选择借款卡
     */
    public static final String LENDENGINE_SELECT_LEND_CARD = "00019";
    

    /**
     * 执行资方试算-轻资产
     */
    public static final String LENDENGINE_LIGHT_LEND_SCHEMA_FEE_CALC = "00022";

    /**
     * 执行借款校验
     */
    public static final String LENDENGINE_LEND_VALIDATE = "00023";

    /**
     * 中断（借款校验拦截）
     */
    public static final String LENDENGINE_LEND_VALIDATE_QUIT = "00024";


    /**
     * 执行轻资产放款
     */
    public static final String LENDENGINE_LIGHT_FUND = "00025";

    /**
     * 执行重资产放款
     */
    public static final String LENDENGINE_HEAVY_FUND = "00026";

    /**
     * 校验放款参数
     */
    public static final String LENDENGINE_VALIDATE_FUND_PARAMETER = "00047";

    /**
     * 中断（放款参数校验拦截）
     */
    public static final String LENDENGINE_VALIDATE_FUND_PARAMETER_QUIT = "00048";

    /**
     * 校验（放款参数校验拦截）
     */
    public static final String LENDENGINE_VALIDATE_FUND_PARAMETER_VALID = "20201";


    /**
     * 执行贷中审核
     */
    public static final String LENDENGINE_LOAN_AUDIT = "00028";

    /**
     * 中断（风控拒绝）-重
     */
    public static final String LENDENGINE_LOAN_AUDIT_QUIT = "00039";

    /**
     * 执行放款要素校验策略
     * sit: nodeKey70297389
     * todo策略结点：nodeKey47009574
     */
    public static final String LENDENGINE_FUND_VALIDATE_STRATEGY = "00046";

    /**
     * 中断（放款策略拦截)
     */
    public static final String LENDENGINE_FUND_VALIDATE_STRATEGY_QUIT = "00045";

    /**
     * 执行资方放款
     */
    public static final String LENDENGINE_BANK_FUND = "00029";

    /**
     * 执行放款轮询
     */
    public static final String LENDENGINE_FUND_ROTATION = "00031";

    /**
     * 执行资金路由策略
     */
    public static final String LENDENGINE_RESELECT_BANK_ROUTER = "00052";

    /**
     * 执行资金路由--重建订单
     */
    public static final String LENDENGINE_REBUILD_BANK_ROUTER = "00055";



    /**
     * 执行二次风控命中策略
     * sit:nodeKey59013104
     * nodeKey9064597
     */
    public static final String LENDENGINE_SECOND_LOAN_AUDIT_STRATEGY = "00044";

    /**
     * 执行二次风控
     *
     */
    public static final String LENDENGINE_SECOND_LOAN_AUDIT = "00034";

    /**
     * 中断（二次风控拒绝）
     *
     */
    public static final String LENDENGINE_SECOND_LOAN_AUDIT_QUIT = "00040";

    /**
     * 执行hold帐决策
     */
    public static final String LENDENGINE_LOAN_HOLD_STRATEGY = "00036";


    /**
     * 等待hold帐结束
     */
    public static final String LENDENGINE_WAIT_LOAN_HOLD = "00037";


    /**
     * 执行重转轻策略
     * sit:     nodeKey48491524
     * 策略执行： nodeKey48491524
     */
    public static final String LENDENGINE_EXECUTE_HEAVY_TO_LIGHT_STRATEGY = "00041";


    /**
     * 发送放款结果消息
     */
    public static final String LENDENGINE_SECURITYLEND_LENDRESULT = "00042";


    /**
     * 小贷放款/
     */
    public static final String LENDENGINE_FUND_PATH_FOUCOUSLOAN = "00053";

    /**
     * 执行白名单策略-轻
     */
    public static final String LENDENGINE_LIGHT_WHITE_LIST_STRATEGY = "00062";

    /**
     * 获取资方头寸-轻
     */
    public static final String LENDENGINE_LIGHT_TC_STRATEGY = "00063";

    /**
     * 执行准入策略-轻
     */
    public static final String LENDENGINE_LIGHT_AD_STRATEGY = "00064";

    /**
     * 执行排序策略-轻
     */
    public static final String LENDENGINE_LIGHT_SORT_STRATEGY = "00065";

    /**
     * 执行矩阵授信
     */
    public static final String LENDENGINE_LIGHT_EXCUTE_MATRIX_APPLY = "00070";


    /**
     *  中断（轻资产预借款授信失败）
     */
    public static final String LENDENGINE_LIGHT_EXCUTE_MATRIX_APPLY_QUIT = "00075";

    /**
     *  重转轻成功
     */
    public static final String LENDENGINE_HEAVY_TO_LIGHT_SUCCESS = "00067";

    /**
     *  重转轻成功失败
     */
    public static final String LENDENGINE_HEAVY_TO_LIGHT_FAILED = "00082";

    /**
     * 借款金额更新
     */
    public static final String LENDENGINE_LEND_AMOUNT_UPDATE = "00091";

    /**
     * 借款方案校验
     */
    public static final String LENDENGINE_LEND_SOLUTION_CHECK = "00092";

    /**
     * 额度恢复
     */
    public static final String LENDENGINE_CANCEL_DEDUCT_AVAILABLE_LIMIT = "00095";

    /**
     * 取消核心订单
     */
    public static final String LENDENGINE_CANCEL_LOAN_CORE_ORDER = "00099";

    /**
     *  闪付校验借款参数
     */
    public static final String LENDENGINE_DCP_CHECK_VALID_PARAMS = "10001";

    /**
     *  闪付校验借款参数退出
     */
    public static final String LENDENGINE_DCP_CHECK_VALID_PARAMS_QUIT = "11000";

    /**
     *  闪付路由资方
     */
    public static final String LENDENGINE_DCP_SELECT_BANK = "10003";

    /**
     * 执行贷中审核-非断直连
     */
    public static final String LENDENGINE_COMMON_LOAN_AUDIT = "02001";

    /**
     * 断直连-风险一审开始执行
     */
    public static final String LENDENGINE_CUT_LINE_LOAN_AUDIT_FIRST = "02003";

    /**
     * 断直连-风险二审拒绝
     */
    public static final String LENDENGINE_CUT_LINE_LOAN_AUDIT_SECOND_FAIL = "02020";

    /**
     * 断直连-风险二审通过
     */
    public static final String LENDENGINE_COMMON_LOAN_AUDIT_SECOND_SUCCESS = "02005";

    /**
     * 断直连-小贷三审开始执行
     */
    public static final String LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD = "02006";

    /**
     * 断直连-小贷三审拒绝
     */
    public static final String LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD_FAIL = "02007";

    /**
     * 断直连-小贷三审成功
     */
    public static final String LENDENGINE_CUT_LINE_FOCUS_LOAN_AUDIT_THIRD_SUCCESS = "02008";

    /**
     * 贷中-借款-执行资方路由-执行打标策略
     */
    public static final String LENDENGINE_DO_LOAN_MARK_STRATEGY = "02004";

    /**
     * 贷中-闪付-执行打标策略
     */
    public static final String LENDENGINE_DO_FLASH_PAY_MARK_STRATEGY = "02021";

    /**
     * 优惠券核销
     */
    public static final String LENDENGINE_COUPON_REDEEM = "02023";

    /**
     * 优惠券恢复
     */
    public static final String LENDENGINE_COUPON_RESTORE = "02024";

    /**
     * 用户管制校验
     */
    public static final String LENDENGINE_USER_CODES_VALIDATION = "02025";

    /**
     * 借款提交数据获取
     */
    public static final String LENDENGINE_SUBMIT_DATA_ASSEMBLE = "00145";

    /**
     * 后置补件+阻断
     */
    public static final String LENDENGINE_BIZ_BLOCK_FOR_SUBMIT = "00146";

    /**
     * 执行借款校验
     */
    public static final String LENDENGINE_LEND_SUBMIT_CHECK = "10100";

    /**
     * 执行借款校验拦截
     */
    public static final String LENDENGINE_LEND_SUBMIT_CHECK_REJECT = "10200";

    /**
     * 执行借款校验拦截
     */
    public static final String LENDENGINE_LEND_SCHEME = "00201";

    /**
     * 协议生成埋点
     */
    public static final String LENDENGINE_PRODUCT_CONTRACT = "00211";

}
