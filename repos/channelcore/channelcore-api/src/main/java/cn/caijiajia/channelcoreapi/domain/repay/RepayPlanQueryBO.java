package cn.caijiajia.channelcoreapi.domain.repay;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款计划查询
 *
 * @author: wuqingwu
 * @create: 2025/02/12 13:44
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayPlanQueryBO {

    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道uid
     */
    private String cuid;
    /**
     * 授信流水号
     */
    private String channelCreditSerial;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 订单状态
     */
    private String orderStatus;


    /**
     * 还款流水号
     */
    private String channelRepaySerial;


    /**
     * 还款结果通知流水号
     */
    private String repayNotifySerial;
}
