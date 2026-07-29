package cn.caijiajia.payment.service.paychannel.cmbcpay.constants;

/**
 * @author lizhenjie
 */
public class CmbcPayConstants {

    public static final String API_DIRECT_PAY = "directPay";
    public static final int RET_COD_SUCCESS = 0;
    public static final String RET_COD_FAILED = "-9";
    // 请求状态
    public static final String RESP_STATE_FINISH = "FIN";
    // 业务处理结果
    public static final String HANDLE_RESULT_SUCCESS = "S";
    /**
     * 网银贷记接口函数名「21.2.1」
     */
    public static final String ONLINE_BANKING_CREDIT_FUNNAM = "NTIBCOPR";
    /**
     * 新交易查询-按业务参考号 接口函数名「21.1.6」
     */
    public static final String TRANS_QUERY_FUNNAM = "NTQRYEBY";
    /**
     * 业务受理返回码
     */
    public static final String ERRCOD = "SUC0000";
    /**
     * 货币类型 10-人民币
     */
    public static final String CURRENCY_TYPE = "10";
    /**
     * 业务模式
     */
    public static final String BUS_COD = "N31010";

    private CmbcPayConstants() {
    }
}
