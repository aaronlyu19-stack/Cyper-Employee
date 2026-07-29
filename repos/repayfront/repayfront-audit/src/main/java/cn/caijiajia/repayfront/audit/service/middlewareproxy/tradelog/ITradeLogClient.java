package cn.caijiajia.repayfront.audit.service.middlewareproxy.tradelog;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;

/**
 * @author liMingLiang
 * @date 2020/3/11
 */
public interface ITradeLogClient {

    void addPolicyArticle(String policyCode, String operator, AuditPolicyArticlePo articlePo);

    void deletePolicyArticle(String policyCode, String operator, AuditPolicyArticlePo before, AuditPolicyArticlePo after);

    void updatePolicyArticle(String policyCode, String operator, AuditPolicyArticlePo before, AuditPolicyArticlePo after);

    void updatePolicyMain(String operator, AuditPolicyMain before, AuditPolicyMain after);
}
