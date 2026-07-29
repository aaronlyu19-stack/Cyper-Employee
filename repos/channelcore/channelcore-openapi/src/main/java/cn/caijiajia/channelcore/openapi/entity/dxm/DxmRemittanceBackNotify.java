package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 退汇回调通知
 * </pre>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmRemittanceBackNotify implements Serializable {

    private static final long serialVersionUID = 3631131238480165037L;
    /**
     * 用信申请单号
     */
    private String loanOrderId;
    /**
     * 客户 ID
     */
    private Long customerId;
    /**
     * 回话ID
     */
    private String sessionId;
    /**
     * 用信审批状态
     * 2-审批成功
     * 3-审批失败
     */
    private Integer loanAuditStatus;
    /**
     * 打款状态
     * 0-未打款
     * 2-打款成功
     * 3-打款失败
     * 4-退票,打款成功后撤销
     */
    private Integer paymentStatus;


}
