package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.repayfront.audit.dto.bpm.input.BpmResultMsgInput;
import cn.caijiajia.repayfront.audit.dto.bpm.output.BpmResultMsgOutput;
import cn.caijiajia.repayfront.audit.service.IBpmResultService;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.bizflow.RepayBizFlowHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditPolicyUpdateBpmLockService;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.constants.TradeStatus;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.ApproverType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatusCode;
import cn.caijiajia.repayfront.repository.auditrecord.dto.AuditRecordUpdateForAuditReq;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/3/10
 */
@Service
public class BpmResultServiceImpl implements IBpmResultService {

    @Autowired
    private AuditPolicyUpdateBpmLockService auditPolicyUpdateBpmLockService;

    @Autowired
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Autowired
    private RepayBizFlowHelper repayBizFlowHelper;

    @Override
    public BpmResultMsgOutput bpmAuditPolicyUpdateResult(BpmResultMsgInput input) {
        if (auditPolicyUpdateBpmLockService.updateForBpmStatus(input.getBizSerial(), input.getBpmAuditStatus() == BpmStatus.STATUS_APPROVED ? AuditStatus.ACCEPTED : AuditStatus.REJECTED)) {
            repayBizFlowHelper.restoreAuditPolicyUpdate(input.getBizSerial());
            return BpmResultMsgOutput.builder().status(TradeStatus.SUCCESS).message("工单已进行处理").build();
        }
        return BpmResultMsgOutput.builder().status(TradeStatus.FAILURE).message("审核策略更新审批锁，更新失败").build();
    }

    @Override
    public BpmResultMsgOutput bpmRepayAuditSubmitResult(BpmResultMsgInput input) {
        AuditRecordUpdateForAuditReq req = AuditRecordUpdateForAuditReq.builder()
            .auditSubmitNo(input.getBizSerial())
            .auditStatusCode(AuditStatusCode.NORMAL)
            .approverType(ApproverType.CUSTOMER_SERVICE)
            .approverId(input.getOperator())
            .build();

        switch (input.getBpmAuditStatus()) {
            case STATUS_APPROVED:
                req.setAuditStatus(AuditStatus.ACCEPTED);
                break;
            case STATUS_REJECTED:
                req.setAuditStatus(AuditStatus.REJECTED);
                break;
            case STATUS_EXPIRED:
                req.setAuditStatus(AuditStatus.REJECTED);
                req.setAuditStatusCode(AuditStatusCode.AUDIT_TIMEOUT_REJECTED);
                req.setApproverType(ApproverType.SYSTEM);
                break;
            default:
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, JSON.toJSONString(input));
        }
        req.setApproverRemark("消息：" + req.getAuditStatus().getCaption());
        auditRecordRepositoryProxy.updateAuditResult(req);
        AuditRecordPo recordPo = auditRecordRepositoryProxy.selectByAuditSubmitNo(req.getAuditSubmitNo())
            .orElseThrow(() -> RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_RECORD_NOT_FOUND, JSON.toJSONString(req)));
        repayBizFlowHelper.restoreRepayAuditSubmit(recordPo.getBizSerial() + ":" + recordPo.getRepayElementNo());
        return BpmResultMsgOutput.builder().status(TradeStatus.SUCCESS).message("工单已进行处理").build();
    }
}
