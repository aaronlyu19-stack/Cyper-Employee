package cn.sunline.cls.param.constants;

/**
 * @Author: Qin Ling
 * @Description: 数禾费项常量
 * @Date:Create：in 2020/4/24 17:15
 */
public class ShuHeBucketConstants {
    //bnp_type
    public static final String PRINCIPAL = "PRINCIPAL";//本金
    public static final String FEE = "FEE";//手续费
    public static final String WARRANTY_FEE = "WARRANTY_FEE";//担保费
    public static final String LATE_FEE = "LATE_FEE";//滞纳金
    public static final String INTEREST = "INTEREST";//罚息
    public static final String MERCHANT_FEE = "MERCHANT_FEE";//服务费
    public static final String EARLY_SETTLE_FEE = "EARLY_SETTLE_FEE";//提前结清手续费
    public static final String AMOUNT = "AMOUNT";//总额
    public static final String COMPOUND_INTEREST = "COMPOUND_INTEREST";//复利

    /**
     * 资产管理咨询费
     */
    public static final String AMC_FEE = "AMC_FEE";

    // -------------  子成分 ---------------
    /**
     * 担保费切点以内
     */
    public static final String WARRANTY_FEE_IN = "WARRANTY_FEE_IN";
    /**
     * 担保费切点以外
     */
    public static final String WARRANTY_FEE_OUT = "WARRANTY_FEE_OUT";
}
