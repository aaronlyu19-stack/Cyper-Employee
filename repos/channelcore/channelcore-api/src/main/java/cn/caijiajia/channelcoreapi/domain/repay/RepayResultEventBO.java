package cn.caijiajia.channelcoreapi.domain.repay;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款结果事件
 *
 * @author: wuqingwu
 * @create: 2025/02/26 18:05
 */
@Getter
@Setter
@ToString
@Builder
@Accessors(chain = true)
public class RepayResultEventBO {

    /**
     * uid
     */
    private String uid;
    /**
     * 借款渠道,如果同时存在多个channel，以列表的形式带出，用英文逗号分隔
     */
    private String channel;
    /**
     * 	API资产包编号
     */
    private String channel_group;
    /**
     * 产品,如果存在多个,以列表形式逗号分隔
     */
    private String productCds;
    /**
     * 订单编号
     */
    private String orderNo;
    /**
     * 还款状态
     */
    private String repayStatus;
    /**
     * 对客失败原因
     */
    private String failCauseForCustomer;
    /**
     * 还款成功金额,单位分
     */
    private Integer repaySuccessAmount;
    /**
     * 还款失败金额,单位分
     */
    private Integer repayFailureAmount;
    /**
     * 本次还款减免金额，单位分
     */
    private Integer reduceAmount;
    /**
     * 本次还款返现金额，单位分
     */
    private Integer rebackAmount;
    /**
     * 本次还款返现渠道（溢缴款、银行卡）
     * DEBIT:还享花溢缴款帐户，DEBIT_CARD:储蓄卡
     */
    private String rebackChannel;
    /**
     * 还款方式:微信,溢缴款等
     */
    private String repayWay;
    /**
     * 业务类型：BT\CASH\API_ASSET等
     */
    private String businessType;
    /**
     * 场景码
     */
    private String sceneCode;
}
