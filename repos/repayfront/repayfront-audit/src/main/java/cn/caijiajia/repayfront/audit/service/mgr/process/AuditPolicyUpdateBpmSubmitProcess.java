package cn.caijiajia.repayfront.audit.service.mgr.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstarctBizFlowProcess;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayfront.audit.service.mgr.process.dto.AuditPolicyUpdateBpmContext;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyUpdateBpmLockService;
import cn.caijiajia.repayfront.middleware.bizflow.AbstractRepayBizFlowProcess;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowProcessCode;
import cn.caijiajia.repayfront.middleware.bpm.IBpmClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Component(value = "apuBpmSubmit")
public class AuditPolicyUpdateBpmSubmitProcess extends AbstractRepayBizFlowProcess<AuditPolicyUpdateBpmContext> {

    @Autowired
    private IBpmClient bpmClient;

    @Autowired
    private AuditPolicyUpdateBpmLockService auditPolicyUpdateBpmLockService;

    @Override
    protected ProcessResult dealProcess(AuditPolicyUpdateBpmContext context) {
        AuditPolicyUpdateBpmContext.BpmSubmitContext bpmSubmitContext = context.getBpmSubmitContext();
        auditPolicyUpdateBpmLockService.lock(bpmSubmitContext.getBizSerial());
        if (bpmSubmitContext.getBpmOrderNo() == null) {
            ParameterThreadLocal.setUid(context.getBpmSubmitContext().getUid());
            ProcessInstanceResp resp = bpmClient.auditPolicyUpdate(bpmSubmitContext.getBpmSimpleForm(), bpmSubmitContext.getBizSerial());
            bpmSubmitContext.setBpmOrderNo(resp.getOrderNo());
        }
        return AbstarctBizFlowProcess.createSuccessProcessResult();
    }

    @Override
    protected BizFlowProcessCode processCode() {
        return BizFlowProcessCode.AUDIT_POLICY_BPM_SUBMIT;
    }
}
