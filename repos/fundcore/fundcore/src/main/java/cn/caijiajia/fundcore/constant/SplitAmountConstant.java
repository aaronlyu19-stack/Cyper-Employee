package cn.caijiajia.fundcore.constant;

/**
 * 分账常量
 *
 * @Author wangjingyuan
 * @Date 2020/6/17 10:16 上午
 * @Version 1.0
 **/
public abstract class SplitAmountConstant {

    /**
     * 资方分账金额
     */
    public static final String BANK_AMOUNT = "bankAmount";

    /**
     * 数禾分账金额
     */
    public static final String SHUHE_AMOUNT = "shuheAmount";

    /**
     * 资方应分未分金额
     */
    public static final String BANK_DUE_AMOUNT = "bankDueAmount";

    /**
     * 主分隔符
     */
    public static final String SPLIT_SYMBOL_1 = "#";

    /**
     * 次分隔符
     */
    public static final String SPLIT_SYMBOL_2 = "|";
    /**
     * 解析特殊分隔符
     */
    public static final String SPLIT_SYMBOL_SPEC = "\\^";
    /**
     * 生成文件特殊分隔符
     */
    public static final String REPAY_SYMBOL_SPEC = "^";

    public static final String SPLIT_SYMBOL_3 = ",";
    // 实还本金
    public static final String REAL_PAY_PRINCIPAL = "realPayPrincipal";

    // 实还利息
    public static final String REAL_PAY_INTEREST = "realPayInterest";

    // 应还罚息
    public static final String SHD_PAY_PENALTY = "shdPayPenalty";

    // 实还罚息
    public static final String REAL_PAY_PENALTY = "realPayPenalty";

    // 应还服务费
    public static final String SHD_PAY_PROCEDURE_FEE = "shdPayProcedureFee";

    // 实还服务费
    public static final String REAL_PAY_PROCEDURE_FEE = "realPayProcedureFee";

    // 实还总金额
    public static final String REAL_AMOUNT = "realAmount";
}
