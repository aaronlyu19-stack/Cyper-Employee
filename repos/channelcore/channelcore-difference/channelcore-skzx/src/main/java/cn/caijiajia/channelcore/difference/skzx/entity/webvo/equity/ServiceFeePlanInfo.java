package cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity;

import lombok.*;

import java.io.Serializable;

/**
 * 权益扣费计划
 *
 * @author liuchenglong
 * @date 2025-07-29 14:41
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ServiceFeePlanInfo implements Serializable {

    private static final long serialVersionUID = 5780064878216926589L;
    /**
     * 唯一流水号
     * 必填
     */
    private String planNo;

    /**
     * 期数
     * 必填
     */
    private String term;

    /**
     * 起始时间 yyyyMMdd
     * 必填；权益变更通知时可选
     */
    private String startDate;

    /**
     * 应还款日 yyyyMMdd
     * 必填；权益变更通知时可选
     */
    private String dueDate;

    /**
     * 状态
     * 0-未结清 2-结清
     * 必填
     */
    private String planStatus;

    /**
     * 应还服务费
     * 必填
     */
    private String serviceFeeAmt;

    /**
     * 实还服务费
     * 必填
     */
    private String actServiceFeeAmt;

    /**
     * 结清日期 yyyyMMdd
     * 可选
     */
    private String dateSettle;

    /**
     * 减免金额
     * 可选
     */
    private String deductAmt;

    /**
     * 退费金额
     * 可选
     */
    private String refundAmt;
}
