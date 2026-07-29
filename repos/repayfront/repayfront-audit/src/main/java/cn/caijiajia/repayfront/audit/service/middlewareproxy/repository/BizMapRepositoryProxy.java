package cn.caijiajia.repayfront.audit.service.middlewareproxy.repository;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.dto.AuditPolicyMainInnerData;
import cn.caijiajia.repayfront.constants.RFInnerCode;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.repository.bizmap.constants.BizMapCode;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author liMingLiang
 * @date 2020/3/11
 */
@Repository
public class BizMapRepositoryProxy {

    private static final String POLICY_MAIN_INNER_DATA_INIT = JSON.toJSONString(AuditPolicyMainInnerData.init());

    @Autowired
    private IBizMapRepository bizMapRepository;

    public AuditPolicyMain selectAuditPolicyMain() {
        return JSON.parseObject(bizMapRepository.selectValueByKeyOrDefault(BizMapCode.AUDIT_POLICY_MAIN, POLICY_MAIN_INNER_DATA_INIT, RFInnerCode.REPAYFRONT), AuditPolicyMainInnerData.class)
            .buildAuditPolicyMain();
    }

}
