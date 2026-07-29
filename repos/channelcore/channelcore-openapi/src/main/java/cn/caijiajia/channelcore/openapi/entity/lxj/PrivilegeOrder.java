package cn.caijiajia.channelcore.openapi.entity.lxj;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

/**
 * 金融权益订单实体
 * 记录客户购买的增值权益及还款状态^^6^^
 */
@Getter
@Setter
public class PrivilegeOrder {
    /**
     * 机构侧权益订单号
     * 用于与外部系统对账
     */
    private String fundPrivilegeOrderNo;

    /**
     * 平台借款申请号
     */
    private String drawReqNo;

    /**
     * 机构借款申请号
     */
    private String fundDrawNo;

    /**
     * 权益产品名称
     * 如"免息券"、"费率折扣包"
     */
    private String privilegeName;

    /**
     * 权益总金额
     * 单位：元（精确到分）
     */
    private BigDecimal privilegeAmt;

    /**
     * 权益生效期数
     * 需与贷款期数匹配
     */
    private Integer privilegeTerm;

    /**
     * 权益购买时间
     * 格式：yyyy-MM-dd HH:mm:ss
     */
    private String privilegePurchaseTime;

    /**
     * 权益激活时间
     * 实际开始计算权益的时间点
     */
    private String privilegeActivateTime;

    /**
     * 订单状态
     * 01-还款中 02-逾期中 
     * 03-已结清 04-已退贷 05-已关单
     */
    private String privilegeStatus;

    /**
     * 实际支付金额
     * 状态为03时必填
     */
    private BigDecimal paidAmount;

    /**
     * 权益结清时间
     * 状态为03时必填
     */
    private String privilegeSettleTime;

    /**
     * 权益退贷时间
     * 状态为04时必填
     */
    private String privilegeCancelTime;

    /**
     * 退贷返还金额
     * 状态为04时必填
     */
    private BigDecimal refundAmount;

    /**
     * 权益过期时间
     * 超过该时间未使用则失效
     */
    private String privilegeExpireTime;

    /**
     * 当前逾期天数
     * 状态为02时必填
     */
    private Integer privilegeOverdueDays;

    /**
     * 权益还款计划明细
     * 包含每期应还/实还金额
     */
    private List<PrivilegeRepayPlan> privilegeRepayPlanList;
}
