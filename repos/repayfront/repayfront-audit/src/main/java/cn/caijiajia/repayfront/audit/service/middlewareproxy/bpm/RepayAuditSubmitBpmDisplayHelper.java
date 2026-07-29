package cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import static cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.util.RepayAuditBpmDisplayUtils.buildFormForArticleName;
import static cn.caijiajia.repayfront.audit.service.middlewareproxy.bpm.util.RepayAuditBpmDisplayUtils.buildFormForArticleValue;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public class RepayAuditSubmitBpmDisplayHelper {

    private RepayAuditSubmitBpmDisplayHelper() {
    }

    public static BpmSimpleForm create(List<AuditPolicyArticlePo> auditPolicyArticlePoList, RepayPolicyUserInfo repayPolicyUserInfo, ArticleMatchInfo articleMatchInfo) {
        auditPolicyArticlePoList = new ArrayList<>(auditPolicyArticlePoList);
        BpmSimpleForm form = BpmSimpleForm.create();
        form.put("UID", repayPolicyUserInfo.getUid());
        putOrderNo(form, repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo());
        Iterator<AuditPolicyArticlePo> iterator = auditPolicyArticlePoList.iterator();
        while (iterator.hasNext()) {
            AuditPolicyArticlePo po = iterator.next();
            if (StringUtils.equals(po.getPolicyCode(), articleMatchInfo.getPolicyCode())) {
                form.putHighlight(buildFormForArticleName(po.getPolicyName(), po.getPolicyMatchAction()), buildFormForArticleValue(po.getAuditPolicyForm(), po.getPolicyMatchAction()));
                iterator.remove();
                break;
            }
        }
        auditPolicyArticlePoList.stream()
            .sorted(Comparator.comparingInt(AuditPolicyArticlePo::getPriority))
            .forEach(po -> form.put(buildFormForArticleName(po.getPolicyName(), po.getPolicyMatchAction()), buildFormForArticleValue(po.getAuditPolicyForm(), po.getPolicyMatchAction())));
        return form;
    }

    private static void putOrderNo(BpmSimpleForm form, RepayAuditElementInfo repayAuditElementInfo) {
        if (repayAuditElementInfo.getRepayCategory() == RepayCategory.BILL) {
            form.put("还享花账期", repayAuditElementInfo.getRepayElementNo());
        } else {
            form.put("订单号", repayAuditElementInfo.getRepayElementNo());
        }
    }
}
