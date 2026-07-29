package cn.caijiajia.accountingoperation.common.req;

import cn.caijiajia.accountingoperation.common.constants.RepayReverseAuditStatusEnum;
import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class WorkOrderForm {
    /**
     * 工单号
     */
    @NotBlank
    private String workOrderNo;

    /**
     * 任务号
     */
    private String taskId;

    /**
     * 审核者
     */
    private String auditor;

    /**
     * 拒绝原因
     */
    private String rejectReason;

    /**
     * 不同的同意者带的状态量不同
     */
    private RepayReverseAuditStatusEnum repayReverseAuditStatusEnum;

}
