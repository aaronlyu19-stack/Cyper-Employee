package cn.caijiajia.channelcore.openapi.entity.xykd;

import lombok.*;

import java.io.Serializable;

/**
 * 小赢快贷权益变更通知实体类
 *
 * @author shaowei.duan
 * @date 2025/7/31
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XykdEquityChangeNotify implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 唯一借款订单号
     */
    private String loanOrderId;
    /**
     * 购买权益交易流水号
     */
    private String benefitTransNo;
    /**
     * 权益包id
     */
    private String benefitId;
    /**
     * 权益包名称
     */
    private String benefitName;
    /**
     * 权益包总价格
     */
    private Long benefitPrice;
    /**
     * 权益包分期支付总期数
     */
    private Integer benefitInstalmentPeriod = 1;
    /**
     * 权益状态
     */
    private String benefitStatus;
    /**
     * 开通时间
     */
    private Long effectTime;
    /**
     * 到期时间
     */
    private Long expireTime;
    /**
     * 退款金额
     */
    private Long refundAmount;
    /**
     * 退款时间
     */
    private Long refundTime;
    /**
     * 创建时间
     */
    private Long createTime;
}
