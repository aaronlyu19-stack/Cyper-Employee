package cn.caijiajia.repayfront.common.constant;

/**
 * Created by zengxiaojie on 2019/07/03.
 */
public interface Constants {

    /**
     * 还款检查结果的埋点key
     */
    String REPAY_CHECK_RESULT_METRIC_KEY = "repay_check_result";

    // 常量字符串

    String STRING_SCENE_CODE = "sceneCode";
    String STRING_Y = "Y";
    String STRING_N = "N";
    String STRING_DELIMITER = "|";

    String MIDDLE_LINE_SPLIT_CHAR = "-";
    String STRING_LOWER_NULL = "null";
    String STRING_UPPER_NULL = "NULL";
    String STRING_UPPER_REPAYFRONT = "REPAYFRONT";

    // Bean 名称常量
    String STRING_SINGLE_CLEAR_REPAY_BEAN_NAME = "singleClearRepay";
    String STRING_MULTI_CLEAR_REPAY_BEAN_NAME = "multiClearRepay";

    // Bizflow 业务流程名称
    String REPAY_CHECK_BIZFLOW_BIZKEY = "repayfrontgray";
    String REPAY_CHECK_BIZFLOW_BIZKEY_V2 = "RepayFront_Check_V2";

    String RECOMMEND_SET = "Recommend_Set";

    /****************动态视图埋点节点编号  start*****************/
    String FLOWTRANCE_REPAY_GRAY = "11106";//置灰待还分期

    String FLOWTRANCE_EARLY_AUDIT = "11204";//审核提前结清还款
    String FLOWTRANCE_REPAY_CHECK_FUND = "11205";//检查资方还款规则
    String FLOWTRANCE_REPAY_CHECK_PRODUCT = "11206";//检查产品还款规则
    String FLOWTRANCE_REPAY_TOOL = "11208";//执行三方支付露出规则


    String FLOWTRANCE_EARLY_AUDIT_PRE = "11303";//执行提前结清预审
    String FLOWTRANCE_EARLY_AUDIT_INTERRUPT = "11304";//中断-不允许提交结清审核
    String FLOWTRANCE_EARLY_AUDIT_SUBMIT = "11305";//提交提前结清审核
    String FLOWTRANCE_EARLY_AUDIT_DEAL = "11306";//执行提前结清审核
    String FLOWTRANCE_EARLY_AUDIT_RESULT = "11307";//通知提前结清审核结果


    /****************动态视图埋点节点编号  end*****************/

    /**
     * 还款置灰按模式检查-参数业务异常
     */
    String METRIC_REPAY_GRAY_CHECK_PARAM_BIZ_ERROR = "metric_repay_gray_check_param_biz_error";
    /**
     * 还款置灰按模式检查-聚合结果兜底分期跳期还款
     */
    String METRIC_REPAY_GRAY_CHECK_RESULT_STAGE_ORDER_ERROR = "metric_repay_gray_check_result_stage_order_error";
    /**
     * 还款置规则切换账务车间对比验证结果
     */
    String METRIC_REPAY_RULE_SWITCH_ACCOUNTING_CHECK_RESULT = "metric_repay_rule_switch_accounting_check_result";
    /**
     * 还款置规则切换资金车间(新)对比验证结果
     */
    String METRIC_REPAY_RULE_SWITCH_FUND_NEW_CHECK_RESULT = "metric_repay_rule_switch_fund_new_check_result";
    /**
     * 资金车间还款模块灰度配置key
     */
    String FUND_REPAY_CHECK_GRAY = "REPAY_CHECK";
    /**
     * 资金车间还款模块灰度配置全量资方
     */
    String FUND_ALL_BANK_GRAY = "ALL_BANK";
    /**
     * 资产默认属性 DEL:自营
     */
    String CHANNEL_DEFAULT_DIMENSION_VAL = "DEL";

    /**
     * 开关标识
     */
    String OPEN = "OPEN";
    /**
     * 默认
     */
    String DEFAULT = "DEFAULT";
    /**
     * 默认
     */
    String EARLY_SETTLE_FLAG = "EARLY_SETTLE_FLAG";
}
