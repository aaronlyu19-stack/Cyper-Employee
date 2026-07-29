package cn.caijiajia.repayfront.repository.auditpolicy.impl;

import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.repository.auditpolicy.IAuditPolicyRepository;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.AuditPolicyStatusCode;
import cn.caijiajia.repayfront.repository.auditpolicy.po.AuditPolicyArticlePo;
import cn.caijiajia.repayfront.repository.auditpolicy.service.AuditPolicyDao;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Repository
public class AuditPolicyRepositoryImpl implements IAuditPolicyRepository {

    @Autowired
    private AuditPolicyDao auditPolicyDao;

    @Override
    public void insertOne(AuditPolicyArticlePo po) {
        auditPolicyDao.insertOne(po);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void updateBatch(List<AuditPolicyArticlePo> policyPoList) {

        for (AuditPolicyArticlePo auditPolicyArticlePo : policyPoList) {
            int effectCount = auditPolicyDao.updateOneByPolicyCode(auditPolicyArticlePo);
            if (effectCount <= 0) {
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.DATABASE_DML_NO_EFFECT, JSON.toJSONString(auditPolicyArticlePo));
            }
        }
    }

    @Override
    public List<AuditPolicyArticlePo> selectByStatusList(List<AuditPolicyStatusCode> statusCodeList) {
        return auditPolicyDao.select(statusCodeList);
    }
}
