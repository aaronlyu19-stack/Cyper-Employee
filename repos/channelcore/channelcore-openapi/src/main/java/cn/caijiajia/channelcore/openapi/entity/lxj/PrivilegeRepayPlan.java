package cn.caijiajia.channelcore.openapi.entity.lxj;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

/**
 * 权益分期还款明细
 * 记录每期还款状态及金额构成^^6^^
 */
@Getter
@Setter
public class PrivilegeRepayPlan {
    /**
     * 还款期次
     * 从1开始递增
     */
    private Integer periodNo;

    /**
     * 应还款日
     * 格式：yyyy-MM-dd
     */
    private String dateDue;

    /**
     * 最早可还款时间
     * 格式：yyyy-MM-dd HH:mm:ss
     */
    private String timeRepayEarliest;

    // 应还金额组
    private BigDecimal deserveTotalAmt;
    private BigDecimal deservePrinAmt;
    private BigDecimal deserveIntAmt;
    private BigDecimal deserveOintAmt;
    private BigDecimal deserveLateFeeAmt;
    private BigDecimal deserveOtherFeeAmt;

    // 实还金额组
    private BigDecimal actTotalAmt;
    private BigDecimal actPrinAmt;
    private BigDecimal actIntAmt;
    private BigDecimal actOintAmt;
    private BigDecimal actLateFeeAmt;
    private BigDecimal actOtherFeeAmt;

    // 减免金额组
    private BigDecimal actDeductTotalAmt;
    private BigDecimal actDeductPrinAmt;
    private BigDecimal actDeductIntAmt;
    private BigDecimal actDeductOintAmt;
    private BigDecimal actDeductLateFeeAmt;
    private BigDecimal actDeductOtherFeeAmt;

    /**
     * 扣款方式
     * 01-系统扣款 02-主动还款
     */
    private String payType;

    /**
     * 当期状态
     * 01-待还款 02-逾期中 03-已结清
     */
    private String status;

    /**
     * 当前逾期天数
     * 状态为02时必填
     */
    private Integer overdueDays;

    /**
     * 结清时间
     * 状态为03时必填
     */
    private String settleTime;

    /**
     * 业务备注
     * 记录特殊处理情况
     */
    private String remark;
}
