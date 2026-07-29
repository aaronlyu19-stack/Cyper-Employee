package cn.caijiajia.repayfront.controller.builder;

import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;
import com.google.common.collect.Lists;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public class AuditPolicyFormBuilder {

    private AuditPolicyForm form = new AuditPolicyForm();

    private AuditPolicyFormBuilder() {
    }

    public static AuditPolicyFormBuilder builder() {
        AuditPolicyFormBuilder builder = new AuditPolicyFormBuilder();
        builder.form.setAuditPolicySectionList(Lists.newArrayList());
        return builder;
    }

    public AuditPolicyForm build() {
        return form;
    }

    public AuditPolicyFormBuilder setMatchSection(AuditPolicyForm.AuditPolicySection section) {
        form.setPolicyMatchActionSection(section);
        return this;
    }

    public AuditPolicyFormBuilder addPolicySection(AuditPolicyForm.AuditPolicySection section) {
        form.getAuditPolicySectionList().add(section);
        return this;
    }
}
