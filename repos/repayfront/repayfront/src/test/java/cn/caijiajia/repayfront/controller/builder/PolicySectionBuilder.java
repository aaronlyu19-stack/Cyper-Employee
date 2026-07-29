package cn.caijiajia.repayfront.controller.builder;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.IAuditPolicyOption;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionDefinitionConstants;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public class PolicySectionBuilder {

    AuditPolicyForm.AuditPolicySection section = new AuditPolicyForm.AuditPolicySection();

    private PolicySectionBuilder() {
    }

    public static PolicySectionBuilder builder() {
        return new PolicySectionBuilder();
    }

    public AuditPolicyForm.AuditPolicySection build() {
        return section;
    }

    public PolicySectionBuilder setSectionCode(AuditPolicySectionCode sectionCode) {
        section.setCode(sectionCode.name());
        section.setOptionList(Lists.newArrayList());
        return this;
    }

    public <T extends IAuditPolicyOption> PolicySectionBuilder addOption(T optionCode, List<String> valueList) {
        AuditPolicyForm.AuditPolicySection.Option option = new AuditPolicyForm.AuditPolicySection.Option();
        option.setCode(optionCode.name());
        option.setValueList(valueList);
        section.getOptionList().add(option);
        return this;
    }

    public PolicySectionBuilder setMatchAction(PolicyMatchActionCode actionCode, List<String> valueList) {
        section.setCode(AuditPolicySectionDefinitionConstants.POLICY_MATCH_ACTION_SECTION_CODE);
        AuditPolicyForm.AuditPolicySection.Option option = new AuditPolicyForm.AuditPolicySection.Option();
        option.setCode(actionCode.name());
        option.setValueList(valueList);
        section.setOptionList(Lists.newArrayList(option));
        return this;
    }
}
