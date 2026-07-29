package cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyMgrOperate;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class AuditPolicyArticleMgrPost {
    /**
     * 策略编码
     */
    @NotBlank(message = "policyCode「策略编码」不能为空")
    private String policyCode;

    /**
     * 策略名称
     */
    @NotBlank(message = "policyName「策略名称」不能为空")
    private String policyName;

    /**
     * 审批优先级，0为不启用，从1开始计数
     */
    @NotNull(message = "priority「审批优先级」不能为空")
    private Integer priority;

    /**
     * 策略详细表单
     */
    @Valid
    private AuditPolicyForm auditPolicyForm;

    /**
     * 操作
     */
    @NotNull(message = "operate「操作」不能为空")
    private AuditPolicyMgrOperate mgrOperate;
}
