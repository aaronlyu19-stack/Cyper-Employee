package cn.caijiajia.fundcore.constant.cutline;

/**
 * 断直连常量池
 *
 * @author chenyeting
 * @date 2022-11-28
 */
public class CutLineConstant {

    // 业务编码 资方授信
    public static final String CF_RA001 = "CF_RA001";
    // 放款申请
    public static final String CF_FC001 = "CF_FC001";
    // 放款查询
    public static final String CF_FC002 = "CF_FC002";

    /**
     * 授信申请
     */
    public static final String CF_FC003 = "CF_FC003";

    /**
     * 交易申请接口包含了：授信申请、放款申请、提额申请、信息提交
     */
    public static final String CF_FC004 = "CF_FC004";

    // 空字符串
    public static final String EMPTY_STR = "";

    // 借款准入策略和授信路由策略
    public static final String SCENE_STR = "scene";
    public static final String CHANNEL_STR = "channel";

    // 授信路由是否强制查询focusLoan的结果key
    public static final String FORCE_QUERY = "forceQuery";


    /**
     * le借款申请相关的key
     */
    public static final String EXT_INFO = "extInfo";

    /**
     * 断直连小贷融合模式 中禾信融合模式 非断直连的正常模式
     */
    public static final String BUSINESS_MODE = "businessMode";
    public static final String EXECUTE_MODE = "executeMode";
    public static final String CUT_LINE_FOCUS_LOAN_MIX_MODE = "CUT_LINE_FOCUS_LOAN_MIX_MODE";
    public static final String CUT_LINE_ZHX_MIX_MODE = "CUT_LINE_ZHX_MIX_MODE";

    /**
     * ac 重资产申请授信的key
     */
    public static final String HEAVY_CREDIT_PARAM = "heavyCreditParam";
    /**
     * 授信申请扩展字段的key
     */
    public static final String PARAMS = "params";
    /**
     * 三审策略结果key
     */
    public static final String AUDIT_PARAM = "auditParam";

    /**
     * 断直连模式——朴道
     */
    public static final String CUT_LINE_MODE = "CUT_LINE_MODE";

    /**
     * 断直连信息提交-默认授信流程
     */
    public static final String CUT_LINE_SUBMIT_INFO = "cutLineSubmitInfo";

    /**
     * 断直连授信申请
     */
    public static final String CUT_LINE_CREDIT_APPLY = "cutLineCreditApply";

    /**
     * 断直连放款申请
     */
    public static final String CUT_LINE_LEND_APPLY = "cutLineLendApply";

    /**
     * 断直连提额申请
     */
    public static final String CUT_LINE_INCREASE_APPLY = "cutLineIncreaseApply";

    /**
     * 断直连信息提交-放款流程
     */
    public static final String CUT_LINE_LEND_SUBMIT_INFO = "cutLineLendSubmitInfo";

    public static final String NOT_CUT_LINE_SUBMIT_INFO_ASSET_ID = "notCutLineSubmitInfoAssetId";
}
