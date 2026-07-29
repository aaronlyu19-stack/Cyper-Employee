package cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.util;

import cn.caijiajia.repayfront.audit.util.AuditPolicyDisplayUtils;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public class RepayAuditBpmDisplayUtils {

    private RepayAuditBpmDisplayUtils() {
    }

    public static String buildFormForArticleName(String policyName, PolicyMatchActionCode policyMatchAction) {
        return policyName + " - " + policyMatchAction.getCaption();
    }

    public static String buildFormForArticleName(String policyName, PolicyMatchActionCode policyMatchAction, AuditPolicyStatusCode status) {
        return policyName + " - " + policyMatchAction.getCaption() + "「" + status.getCaption() + "」";
    }

    public static String buildFormForArticleValue(AuditPolicyForm auditPolicyForm, PolicyMatchActionCode policyMatchActionCode) {
        StringBuilder builder = new StringBuilder();
        int no = 0;
        for (AuditPolicyForm.AuditPolicySection section : auditPolicyForm.getAuditPolicySectionList()) {
            no++;
            String sectionDisplay = AuditPolicyDisplayUtils.sectionDesc(section);
            builder.append(no).append(". ").append(sectionDisplay).append("\n");
        }
        if (policyMatchActionCode == PolicyMatchActionCode.AUTO_REJECTED) {
            List<String> valueList = auditPolicyForm.getPolicyMatchActionSection().getOptionList().get(0).getValueList();
            no++;
            builder.append(no).append(". ").append("审核拒绝hold住时间：").append(valueList.get(0)).append("分钟\n");
            no++;
            builder.append(no).append(". ").append("审核拒绝失败原因：").append(valueList.get(1)).append("\n");
        }
        return builder.toString();
    }
}
