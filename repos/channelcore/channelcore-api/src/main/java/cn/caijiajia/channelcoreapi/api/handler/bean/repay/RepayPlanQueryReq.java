package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 借据查询请求
 *
 * @author: wuqingwu
 * @create: 2025/02/11 20:32
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayPlanQueryReq extends BaseReq {

    private static final long serialVersionUID = 6146713310196908944L;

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
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;
    /**
     * 还款结果通知流水号
     */
    private String repayNotifySerial;

}
