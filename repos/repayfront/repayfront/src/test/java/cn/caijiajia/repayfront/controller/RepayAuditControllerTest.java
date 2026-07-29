package cn.caijiajia.repayfront.controller;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.status.AuditPolicyMgrOperate;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleMgrPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import cn.caijiajia.repayfront.audit.service.policydefinition.constants.AuditPolicySectionCode;
import cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.req.MgrAuditPolicyPostReq;
import org.junit.Test;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/4/23 18:03
 **/
public class RepayAuditControllerTest {

    @Test
    public void repayAuditPreSubmit() {
    }
    @Test
    public void mainGet() {
    }

    @Test
    public void listGet() {
    }

    @Test
    public void post() {

        AuditPolicyMain main = new AuditPolicyMain();
        main.setEnabled(true);
        main.setAutoPassWaitInterval(45);

        AuditPolicyArticleMgrPost post = new AuditPolicyArticleMgrPost();
        post.setPolicyCode(AuditPolicySectionCode.CUSTOMER_GROUP.name());
        post.setMgrOperate(AuditPolicyMgrOperate.ONLINE);
        post.setPriority(1);

    }
}