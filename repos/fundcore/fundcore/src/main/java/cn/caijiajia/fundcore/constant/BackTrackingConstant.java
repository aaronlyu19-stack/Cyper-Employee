package cn.caijiajia.fundcore.constant;

/**
 * @author liuchenglong
 * @date 2021/09/27 上午11:37
 */
public class BackTrackingConstant {

    private BackTrackingConstant() {
        // 私有化构造
    }

    /**
     * 再分发标识
     */
    public static final String REDISTRIBUTE_FLAG = "redistributeFlag";

    /**
     * 补录类型
     */
    public static final String INPUT_TYPE = "inputType";

    /**
     * 客户编号
     */
    public static final String MEMBER_ID = "memberId";

    /**
     * 风控补录
     */
    public static final String ISK_INPUT = "iskInput";

    /**
     * 马上征信授权
     */
    public static final String AGREEMENT = "agreement";

    /**
     * 通用征信授权
     */
    public static final String AGREEMENT_COMMON = "agreementCommon";

    /**
     * 借款协议
     */
    public static final String AGREEMENT_LOAN = "agreementLoan";


    /**
     * 补录类型
     * 1:风险补录
     */
    public static final String INPUT_TYPE_ISK = "1";

    /**
     * 补录类型
     * 2:再分发补录
     */
    public static final String INPUT_TYPE_REDISTRIBUTE = "2";

    /**
     * 需要活体影像
     */
    public static final String NEED_IMAGE = "needImage";

    /**
     * 需要
     */
    public static final String NECESSARY = "1";

    /**
     * 不需要
     */
    public static final String UNNECESSARY = "0";


}
