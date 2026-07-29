package cn.caijiajia.repayfront.middleware.bpm;

import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
public interface IBpmClient {

    ProcessInstanceResp auditPolicyUpdate(BpmSimpleForm bpmSimpleForm, String bizSerial);

    BpmStatus auditPolicyUpdateResult(String orderNo);

    ProcessInstanceResp repayAuditSubmit(BpmSimpleForm bpmSimpleForm, String bizSerial);

    BpmStatus repayAuditSubmitResult(String orderNo);
}
