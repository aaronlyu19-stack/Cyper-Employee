package cn.caijiajia.lendengine.service.lend.light;

public class LightRouteConstants {

    /**
     * 轻资产放款路由流程
     */
    public static final String MAIN_PROCESS_KEY_V2 = "PF-20220927110454";
    /**
     * 预借款借款拒绝原因
     */
    public static final String DEFAULT_LOAN_MSG = "抱歉，您的剩余额度暂时无法使用，立刻申请更多额度吧";
    /**
     * 组装节点没有可用资方code,给loandeal落表用
     */
    public static final Integer LIGHT_ASSEMBLY_NO_ASSET_CODE = 900013;
    /**
     * 轻资产路由节点后无可用资方code,给loandeal落表用
     */
    public static final Integer LEND_ROUTE_NO_ASSET_CODE = 900012;
    /**
     * 轻资产预借款无可用资方
     */
    public static final Integer LIGHT_PRELOAN_NO_ASSET_CODE = 900011;
    public static final String ENABLE_STAGE_EMPTY_REASON = "没有可用分期列表";
    public static final String ENABLE_BANK_EMPTY_REASON = "可用资方列表为空";
    public static final String PARAM_NOT_SUPPORT_LIGHT_PRELOAN_REASON = "参数rejectLightPreLoan为true时不支持预借款";
    public static final String BIZ_TYPE_NOT_SUPPORT_LIGHT_PRELOAN_REASON = "仅TT_CASH支持预借款";
    public static final String ERR_DEFAULT_VALUE = "D#999";
    public static final String YES = "YES";
    public static final String NO = "NO";
    /**
     * 轻资产路由
     */
    public static final String LIGHT_ROUTE_V2_BIZ_KEY = "log_monitor_light_route_v2_biz_key";
    // 轻资产路由头寸输入项key后缀
    // 头寸状态key后缀
    public static String TC_STATUS_SUFFIX = "tc_status";
    // 头寸金额key后缀
    public static String TC_JINE_SUFFIX = "TCJINE";
    // 当天至今放款额key后缀
    public static String TC_ZONGJI_SUFFIX = "TCZONGJI";
    /**
     * 头寸充足
     */
    public static Integer TC_ENOUGH = 1;
    /**
     * 头寸不充足
     */
    public static Integer TC_NOT_ENOUGH = 0;
    /**
     * 是否允许借款
     */
    public static String LOAN_ALLOW_TYPE_0 = "0";

    // 轻资产路由重构相关常量
    /**
     * 借款状态
     */
    public static String LOAN_STATUS = "Y";
    // 头寸状态
    public static String TC_ALL_BANK_STATUS = "tc_all_status";

}
