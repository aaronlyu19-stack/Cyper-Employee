package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto.AuditPolicyMainInnerData;
import cn.caijiajia.repayfront.repository.auditpolicy.IAuditPolicyRepository;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/28
 */
@Repository
public class AuditPolicyRepositoryProxy {

    @Autowired
    private IAuditPolicyRepository auditPolicyRepository;

    @Autowired
    private IBizMapRepository bizMapRepository;

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateBatch(AuditPolicyMain policyMain, List<AuditPolicyArticlePo> doPostListForInsert, List<AuditPolicyArticlePo> doPostPoListForUpdate, String operator) {
        bizMapRepository.updateOrInsertValueByKey(BizMapCode.AUDIT_POLICY_MAIN, JSON.toJSONString(AuditPolicyMainInnerData.build(policyMain)), operator);
        doPostListForInsert.forEach(auditPolicyRepository::insertOne);
        auditPolicyRepository.updateBatch(doPostPoListForUpdate);
    }
}
