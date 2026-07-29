package cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy;

import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class AuditPolicyArticleVo {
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
     * 操作人
     */
    @NotNull(message = "operator「操作人」不能为空")
    private String operator;

    /**
     * 策略详细配置
     */
    @Valid
    @NotNull(message = "auditPolicyForm「策略详细配置」不能为空")
    private AuditPolicyForm auditPolicyForm;

    /**
     * 策略状态「已上线、已下线、已删除」
     */
    @NotNull(message = "status「策略状态」不能为空")
    private AuditPolicyStatusCode status;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
