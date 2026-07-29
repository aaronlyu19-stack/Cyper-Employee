package cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicyDropDownEntryDefinition;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition.AuditPolicySectionDefinition;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyDetailDefinitionGetResp {

    /**
     * 审核策略选项
     */
    private List<AuditPolicySectionDefinition> auditPolicySectionList;

    /**
     * 策略匹配操作
     */
    private AuditPolicySectionDefinition policyMatchActionSection;

    /**
     * 下拉列表枚举映射
     */
    private Map<String, List<AuditPolicyDropDownEntryDefinition>> dropDownMap;
}
