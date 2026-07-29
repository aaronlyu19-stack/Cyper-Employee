package cn.caijiajia.repayfront.audit.service.mgr.builder;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.util.AuditPolicySectionDefinitionUtils;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import org.apache.http.util.Args;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/2/28
 */
@Component
public class AuditPolicyRepositoryBuilder {

    @Autowired
    private ModelMapper modelMapper;

    public AuditPolicyArticlePo buildArticlePo(AuditPolicyArticleDbPost auditPolicyArticleDbPost) {
        AuditPolicyArticlePo po = simpleBuildPo(auditPolicyArticleDbPost);
        checkPo(po);
        return po;
    }

    private AuditPolicyArticlePo simpleBuildPo(AuditPolicyArticleDbPost auditPolicyArticleDbPost) {
        AuditPolicyArticlePo po = modelMapper.map(auditPolicyArticleDbPost, AuditPolicyArticlePo.class);
        if (po.getAuditPolicyForm() != null) {
            PolicyMatchActionCode actionCode = AuditPolicySectionDefinitionUtils.mapToPolicyMatchActionCode(auditPolicyArticleDbPost.getAuditPolicyForm().getPolicyMatchActionSection());
            po.setPolicyMatchAction(actionCode);
        }
        return po;
    }

    private void checkPo(AuditPolicyArticlePo po) {
        Args.notBlank(po.getPolicyCode(), "policyCode");
        Args.notBlank(po.getPolicyName(), "policyName");
        Args.notNull(po.getPriority(), "priority");
        Args.notBlank(po.getOperator(), "operator");
        Args.notNull(po.getStatus(), "status");
        Args.notNull(po.getPolicyEdition(), "policyEdition");
    }
}
