package cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyForm;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.util.RepayAuditBpmDisplayUtils.buildFormForArticleName;
import static cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.util.RepayAuditBpmDisplayUtils.buildFormForArticleValue;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public class AuditPolicyUpdateBpmDisplayHelper {

    private AuditPolicyUpdateBpmDisplayHelper() {
    }

    public static BpmSimpleForm create(AuditPolicyMain policyMain, List<AuditPolicyArticleDbPost> dbPostList, Map<String,
            AuditPolicyArticlePo> articlePoMap,Map<String, String> apiChannelNameMap) {
        BpmSimpleForm form = BpmSimpleForm.create();
        if (policyMain != null) {
            form.put("开启提前结清需进入\"客服审核\"", policyMain.getEnabled() ? "是" : "否");
            form.put("系统自动审核通过的等待时间", policyMain.getAutoPassWaitInterval() + "分钟");
            form.put("还款审核单日最大申请次数", policyMain.getAuditSubmitTimes() + "次");
        }
        dbPostList.stream()
            .filter(dbPost -> dbPost.getPriority() > 0)
            .sorted(Comparator.comparingInt(AuditPolicyArticleDbPost::getPriority))
            .forEach(po -> getPut(form, po, articlePoMap,apiChannelNameMap));
        dbPostList.stream()
            .filter(dbPost -> dbPost.getPriority() == 0)
            .forEach(po -> getPut(form, po, articlePoMap,apiChannelNameMap));
        return form;
    }

    private static void getPut(BpmSimpleForm form, AuditPolicyArticleDbPost po, Map<String, AuditPolicyArticlePo> articlePoMap,Map<String, String> apiChannelNameMap) {
        AuditPolicyForm auditPolicyForm;
        String formDisplay = "";
        if (po.getAuditPolicyForm() == null) {
            formDisplay = "注：规则内容未修改\n";
            auditPolicyForm = articlePoMap.get(po.getPolicyCode()).getAuditPolicyForm();
        } else {
            auditPolicyForm = po.getAuditPolicyForm();
        }
        refreshApiChannelDisplay(auditPolicyForm,apiChannelNameMap);
        PolicyMatchActionCode policyMatchActionCode = AuditPolicySectionDefinitionUtils.mapToPolicyMatchActionCode(auditPolicyForm.getPolicyMatchActionSection());
        formDisplay = formDisplay + buildFormForArticleValue(auditPolicyForm, policyMatchActionCode);
        form.put(buildFormForArticleName(po.getPolicyName(), policyMatchActionCode, po.getStatus()), formDisplay);
    }

    private static void refreshApiChannelDisplay(AuditPolicyForm auditPolicyForm, Map<String, String> apiChannelNameMap) {
        auditPolicyForm.getAuditPolicySectionList().stream()
                .filter(item -> AuditPolicySectionCode.BIZ_TYPE.name().equals(item.getCode()))
                .forEach( item ->{
                    item.setApiChannelNameMap(apiChannelNameMap);
                });
    }
}
