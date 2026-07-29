package cn.caijiajia.payment.common.constant;

/**
 * @author liMingLiang
 * @date 2019/9/25
 */
public class ExtendKeyCode {

    //todo 后续可以将此字段下线，下线前要统计使用地方
    @Deprecated
    public static final String REAL_CHANNEL = "realChannel";
    public static final String CMBC_V2 = "cmbcV2";

    /**
     * 付款方信息
     */
    public static final String PAY_ACCN_BR = "payAccnbr";

    /**
     * 代付方式
     */
    public static final String MERCH_PAY_WAY_ENUM = "merchPayWayEnum";

    /**
     * 交易金额,该笔业务的付款金额
     */
    public static final String TRS_AMT = "trsAmt";

    /**
     * 助贷方
     */
    public static final String COLLABORATIVE_ENTITY = "collaborativeEntity";

    private ExtendKeyCode() {
    }
}
