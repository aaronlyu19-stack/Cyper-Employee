package cn.caijiajia.paymentengine.common.constant;

import cn.caijiajia.accountbalance.common.constant.EventEnum;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * Date:2018/12/16
 * Time:下午11:33
 *
 * @author:lilongsheng
 */

public class PaymentengineConstant {
    public static final int TRY_SUCCESS_BIZ_SERIAL_CODE = 30000;
    public static final String TRY_SUCCESS_BIZ_SERIAL_MSG = "该业务流水号已经成功try！";

    public static final int CONFIRM_NOT_BIZ_SERIAL_CODE = 30001;
    public static final String CONFIRM_NOT_BIZ_SERIAL_MSG = "该业务流水号没有try的记录，不能confirm";

    public static final String SYSTEM_NAME = "paymentcore";

    public static final int SUBMIT_OUTTRADENO_BLANK = 30002;
    public static final String SUBMIT_OUTTRADENO_BLANK_MSG = "outTradeNo不能为空";

    public static final String ACCOUNT_TYPE_TO_C = "TO_C";

    /**
     * REPAYMENT("9010", "还款+还款入账"),
     * REVERSE_REPAYMENT("9011", "还款冲销+还款冲销入账"),
     */

    public static final List<String> TC_EVENT = Lists.newArrayList("REPAYMENT", "REVERSE_REPAYMENT", "DEDUCTION", "REVERSE_DEDUCTION", "REPAYMENT_COMPENSATION", "DEDUCTION_COMPENSATION");

    public static final List<EventEnum> DEDUCT_REFERENCE = ImmutableList.of(EventEnum.DEDUCTION, EventEnum.REVERSE_DEDUCTION, EventEnum.DEDUCTION_COMPENSATION);


    /****************动态视图埋点节点编号  start*****************/
    public static final String PAYMENTENGINE_FLOWTRANCE_CHANNEL_STRATEGY_NODE = "00001";
    public static final String PAYMENTENGINE_FLOWTRANCE_CHANNEL_TRY_BIND_CARD_NODE = "00002";
    public static final String PAYMENTENGINE_FLOWTRANCE_CHANNEL_CONFIRM_BIND_CARD_NODE = "00003";
    /****************动态视图埋点节点编号  end*****************/

}
