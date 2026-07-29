package cn.caijiajia.repayfront.repository.auditpolicy;

import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public interface IAuditPolicyRepository {

    void insertOne(AuditPolicyArticlePo po);

    void updateBatch(List<AuditPolicyArticlePo> policyPoList);

    List<AuditPolicyArticlePo> selectByStatusList(List<AuditPolicyStatusCode> statusCodeList);
}
