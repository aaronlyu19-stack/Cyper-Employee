package cn.caijiajia.fundcore.constant;

/**
 * 对账常量
 *
 * @Author wangjingyuan
 * @Date 2019-07-03 14:56
 * @Version 1.0
 **/
public abstract class ReconciliationConstant {

    /**
     * 放款对账
     */
    public static final String TYPE_LEND = "loan";

    /**
     * 还款对账
     */
    public static final String TYPE_REPAY = "repay";

    /**
     * 部分还款
     */
    public static final String TYPE_PART_REPAY = "partRepay";
    /**
     * LPR文件解析
     */
    public static final String TYPE_LPR = "lpr";

    /**
     * 回购
     */
    public static final String BUY_BACK = "buyback";
    /**
     * 回购汇总
     */
    public static final String BUY_BACK_SUM = "buybacksum";

    /**
     * 分润
     */
    public static final String TYPE_REBATE = "rebate";

    /**
     * 代偿对账
     */
    public static final String TYPE_COMPENSATORY = "compensatory";

    /**
     * 支付机构对账
     */
    public static final String TYPE_DEDUCT = "deduct";

    /**
     * 退单对账
     */
    public static final String TYPE_REFUND = "refund";

    /**
     * 代偿
     */
    public static final String TYPE_COMPENSATE = "compensate";

    /**
     * 资方批扣处理
     */
    public static final String TYPE_BATCH_DEDUCTION = "batchDeduction";

    //同步资方分期计划
    public static final String TYPE_SYNC_STAGE_PLAN = "syncStagePlan";

    /**
     * 对账路径
     */
    public static final String RECONCILIATION_PATH = "Reconciliation_%s";
    /**
     * 协议回灌路径
     */
    public static final String ESIGN_RECHARGE_PATH = "EsignRecharge_%s";
    /**
     * 结清证明
     */
    public static final String SETTLE_TYPE = "settleCert";


    /**
     * 结清路径
     */
    public static final String SETTLE_CERT_PATH = "Settle_%s";

    /**
     * 结清路径
     */
    public static final String SETTLE_CERT_LOAN_PATH = "%s_settlement_cert.pdf";

    /**
     * 青岛结清证明路径
     */
    public static final String BQDBANK_SETTLE_CERT_LOAN_PATH = "%s.pdf";

    /**
     * 华瑞银行结清证明路径
     */
    public static final String HRBANK_SETTLE_CERT_LOAN_PATH = "%s_007.pdf";


    // 文本分割标识
    public static final String PARTITION = "|";

    //西安结清证明拼接部分路径
    public static final String XIAN_SETTLE_PROOF = "proof_";

    public static final String CERT_COMPENSATION = "compensation";

    public static final String CERT_LOAN = "loan";
}
