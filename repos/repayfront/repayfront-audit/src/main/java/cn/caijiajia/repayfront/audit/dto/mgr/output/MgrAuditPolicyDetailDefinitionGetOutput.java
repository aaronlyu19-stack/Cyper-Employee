package cn.caijiajia.repayfront.audit.dto.mgr.output;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicyDropDownEntryDefinition;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicySectionDefinition;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyDetailDefinitionGetOutput {

    @Valid
    @NotEmpty(message = "auditPolicySectionList「审核策略选项」不能为空")
    private List<AuditPolicySectionDefinition> auditPolicySectionList;

    @Valid
    @NotNull(message = "policyMatchActionSection「策略匹配执行操作」不能为空")
    private AuditPolicySectionDefinition policyMatchActionSection;

    @Valid
    @NotEmpty(message = "dropDownMap「下拉列表枚举映射」不能为空")
    private Map<String, List<AuditPolicyDropDownEntryDefinition>> dropDownMap;
}
