package cn.caijiajia.repayfront.repository.auditpolicy.po;

import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditPolicyArticlePo {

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
     * 策略详细配置
     */
    @Valid
    @NotNull(message = "auditPolicyForm「策略详细表单」不能为空")
    private AuditPolicyForm auditPolicyForm;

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
     * 策略状态
     */
    @NotNull(message = "status「策略状态」不能为空")
    private AuditPolicyStatusCode status;

    /**
     * 策略版本
     */
    @NotNull(message = "policyEdition「策略版本」不能为空")
    private Integer policyEdition;

    /**
     * 规则匹配后执行操作
     */
    @NotNull(message = "policyMatchAction「规则匹配后执行操作」不能为空")
    private PolicyMatchActionCode policyMatchAction;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
