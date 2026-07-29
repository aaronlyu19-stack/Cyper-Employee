package cn.caijiajia.channelcore.openapi.entity.nwd;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 权益订单信息
 */
@Getter
@Setter
public class NwdBenefitOrderInfo {

    /**
     * 嘉银进件ID
     */
    private String orderId;

    /**
     * 嘉银借款ID
     */
    private String loanId;

    /**
     * 权益订单id
     */
    private String benefitOrderId;

    /**
     * 权益卡名称
     */
    private String benefitName;

    /**
     * 权益卡id
     */
    private String benefitId;

    /**
     * 权益订单状态
     * 1:开通中
     * 2:开通失败
     * 3:开通成功待支付
     * 4:开通成功支付处理中
     * 5:开通成功已支付
     * 6:已全额退款
     * 7:已部分退款
     * 8:权益作废/取消
     * 9:未查询到权益订单
     */
    private String benefitOpenStatus;

    /**
     * 权益开通时间，格式 YYYY-MM-DD HH:mm:ss
     * 当benefitOpenStatus=3/4/5/6/7/8时必传
     */
    private String openTime;

    /**
     * 权益到期时间，格式 YYYY-MM-DD HH:mm:ss
     * 当benefitOpenStatus=3/4/5/6/7/8时必传
     */
    private String expireTime;

    /**
     * 权益退款时间，格式 YYYY-MM-DD HH:mm:ss
     * 当benefitOpenStatus=6或7时必传
     */
    private String refundTime;

    /**
     * 权益退款时间，格式 YYYY-MM-DD HH:mm:ss
     * 当benefitOpenStatus=6或7时必传
     */
    private Integer benefitAmount;

    /**
     * 退款总金额，单位：分
     * 当benefitOpenStatus=6或7时必传
     */
    private Integer refundAmount;

    /**
     * 权益提供方名称
     */
    private String benefitProviderName;

    /**
     * 权益提供方客服电话
     */
    private String benefitProviderPhone;

    /**
     * 权益方客服工作时间
     */
    private String benefitServiceTime;

    /**
     * 权益账单整体付款状态
     * 0:正常
     * 1:逾期
     * 2:结清
     * 当benefitOpenStatus=3/4/5/6/7/8时必传
     */
    private Integer orderState;

    /**
     * 权益账单总期数
     * 当benefitOpenStatus不等于1,2,9时必传
     */
    private Integer orderPeriods;



    /**
     * 权益账单付款计划
     * 当benefitOpenStatus不等于1,2,9时必传
     */
    private List<RepayPlanBenefit> orderRepayPlan;

}