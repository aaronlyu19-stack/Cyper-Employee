package cn.caijiajia.fundcore.service.standard;

public class BizFlowFactsConstants {


    /**
     * 流程暂停
     */
    public static String BIZ_FLOW_PAUSE_STATUS = "pause";

    /**
     * 流程结束
     */
    public static String BIZ_FLOW_EXIT_STATUS = "exit";

    /**
     * 动作执行阶段（CREDIT、LEND）
     */
    public static String ACTION_PHASE_KEY = "actionPhase";

    /**
     * 动作执行时间前后（BEFORE、AFTER）
     */
    public static String TIME_PHASE_KEY = "timePhase";

    public static String BEFORE = "BEFORE";

    public static String AFTER = "AFTER";

    /**
     * 标识当前节点执行完成，会到下一个节点
     */
    public static String BIZ_FLOW_SUCCESS_STATUS = "success";

    public static String STRING_CONNECTOR_UNDERLINE = "_";
    public static String UPLOAD_INFO = "UPLOAD_INFO";

    /**
     * 获取分期计划异步业务流配置key
     */
    public static String SYNC_REPAY_PLAN_KEY = "syncRepayPlan";

    /**
     * 获取资料上传异步业务流配置key
     */
    public static String UPLOAD_INFO_KEY = "uploadInfo";

    /**
     * 获取资料下载异步业务流配置key
     */
    public static String DOWN_INFO_KEY = "downLoadInfo";

    /**
     * 还款计划同步资方业务流配置key
     */
    public static String SYNC_PLAN_TO_FUND = "syncPlanToFund";

    /**
     * 策略配置的文件传输类型（影像活体）
     */
    public static String UPLOAD_INFO_IMAGE_KEY = "idImage";

    /**
     * 策略配置的文件传输类型（协议）
     */
    public static String UPLOAD_INFO_CONTRACT_KEY = "contract";

    /**
     * 策略配置的文件传输类型（营业执照）
     */
    public static String UPLOAD_INFO_LICENSE_IMAGE_KEY = "licenseImage";

    /**
     * 策略配置的文件传输类型（客户信息）
     */
    public static String UPLOAD_INFO_CUSTOMER_INFO_KEY = "customerInfo";

    /**
     * 还款计划来源-银行
     */
    public static String REPAY_PLAN_SOURCE_FROM_BANK = "BANK";

    /**
     * 授信检查不通过文案
     */
    public static String CREDIT_CHECK_FAIL_MESSAGE = "creditCheckFailMessage";

    /**
     * 贷后数据通知
     */
    public static String COMPENSATORY_NOTIFY = "compensatoryNotify";


    /**
     * 个性化阶段附加
     */
    public static String CUSTOMER_ACTION_PHASE_KEY = "customerActionPhase";

}
