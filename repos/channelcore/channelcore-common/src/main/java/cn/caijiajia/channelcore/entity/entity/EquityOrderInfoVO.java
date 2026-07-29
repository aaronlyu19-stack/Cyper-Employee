package cn.caijiajia.channelcore.entity.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * 分期计划
 */
@Getter
@Setter
@ToString
public class EquityOrderInfoVO {

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;

    /**
     * 权益订单号
     */
    private String equityOrderNo;

    /**
     * 权益状态 (INIT, OPEN, REFUNDING, REFUND, CLOSED, EXPIRED)
     */
    private String equityStatus;

    /**
     * CANCEL（取消开通）、CLOSE（关闭）
     */
    private String changeType;


    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 开通时间
     */
    private Date openAt;

    /**
     * 订单关闭时间
     */
    private Date  expireDate;


    /**
     * 权益信息
     */
    private EquityInfoVO equityInfo;

    /**
     * 渠道权益支付信息
     */
    private EquityOrderPayVO payInfo;

    /**
     * 渠道权益退款信息
     */
    private EquityOrderRefundVO refundInfo;

    /**
     * 订单放款时间
     */
    private Date  loanDate;

    /**
     * 行权url
     */
    private String equityUserUrl;
}
