package cn.caijiajia.repayfront.middleware.bpm.impl;

import cn.caijiajia.flowplus.common.req.ProcessInstanceReq;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.repayfront.middleware.bpm.IBpmClient;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmBizCode;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.middleware.bpm.service.RepayFrontBpmService;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/3/5
 */
@Service
public class BpmClientImpl implements IBpmClient {

    @Autowired
    private RepayFrontBpmService repayFrontBpmService;

    @Override
    public ProcessInstanceResp auditPolicyUpdate(BpmSimpleForm bpmSimpleForm, String bizSerial) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("keyName", bpmSimpleForm.getKeyName());
        variables.put("keyValue", bpmSimpleForm.getKeyValue());
        variables.put("bizSerial", bizSerial);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
            .summary("提前结清策略审核")
            .variables(variables)
            .build();
        return repayFrontBpmService.submit(processInstanceReq, BpmBizCode.AUDIT_POLICY_UPDATE);

    }

    @Override
    public BpmStatus auditPolicyUpdateResult(String orderNo) {
        return repayFrontBpmService.result(BpmBizCode.AUDIT_POLICY_UPDATE, orderNo);
    }

    @Override
    public ProcessInstanceResp repayAuditSubmit(BpmSimpleForm bpmSimpleForm, String bizSerial) {
        Map<String, Object> variables = Maps.newHashMap();
        variables.put("keyName", bpmSimpleForm.getKeyName());
        variables.put("keyValue", bpmSimpleForm.getKeyValue());
        variables.put("bizSerial", bizSerial);
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
            .summary("提前结清还款客服审核")
            .variables(variables)
            .build();
        return repayFrontBpmService.submit(processInstanceReq, BpmBizCode.REPAY_AUDIT_SUBMIT);
    }

    @Override
    public BpmStatus repayAuditSubmitResult(String orderNo) {
        return repayFrontBpmService.result(BpmBizCode.REPAY_AUDIT_SUBMIT, orderNo);
    }
}
