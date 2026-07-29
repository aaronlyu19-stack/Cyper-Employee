package cn.caijiajia.repayfront.audit.service.middlewareproxy.producer;

import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.middleware.mq.producer.IRepayMqProducer;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditMonitorMsg;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.ApproverType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditBizType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatusCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/3/12
 */
@Service
public class RepayAuditMonitorMsgHelper {

    @Autowired
    private IRepayMqProducer repayMqProducer;

    public void sendMsgForAuditSubmit(ArticleMatchInfo articleMatchInfo, RepayPolicyUserInfo repayPolicyUserInfo, AuditStatus auditStatus) {
        RepayAuditMonitorMsg msg = assembleCommon(articleMatchInfo, repayPolicyUserInfo);
        msg.setApproverType(articleMatchInfo.getPolicyMatchAction() == PolicyMatchActionCode.MANUAL_AUDIT ?
            ApproverType.CUSTOMER_SERVICE : ApproverType.SYSTEM);
        msg.setSpecialStatusCode(AuditStatusCode.NORMAL);
        msg.setAuditStatus(auditStatus);
        repayMqProducer.sendRepayAuditMonitorMsg(msg);
    }

    public RepayAuditMonitorMsg sendMsgForTimeOutErrorAutoDealFinished(RepayAuditSubmitBpmContext context) {
        RepayAuditMonitorMsg msg = assembleCommon(context.getArticleMatchInfo(), context.getRepayPolicyUserInfo());
        msg.setApproverType(ApproverType.SYSTEM);
        msg.setSpecialStatusCode(AuditStatusCode.AUDIT_TIMEOUT_REJECTED);
        msg.setAuditStatus(AuditStatus.REJECTED);
        repayMqProducer.sendRepayAuditMonitorMsg(msg);
        return msg;
    }

    public RepayAuditMonitorMsg sendMsgForOverTimeAutoDealFinished(RepayAuditSubmitBpmContext context, AuditStatus status) {
        RepayAuditMonitorMsg msg = assembleCommon(context.getArticleMatchInfo(), context.getRepayPolicyUserInfo());
        msg.setApproverType(ApproverType.SYSTEM);
        msg.setSpecialStatusCode(AuditStatusCode.NORMAL);
        msg.setAuditStatus(status);
        repayMqProducer.sendRepayAuditMonitorMsg(msg);
        return msg;
    }

    public RepayAuditMonitorMsg sendMsgForAuditFinished(RepayAuditSubmitBpmContext context, ApproverType approverType) {
        RepayAuditMonitorMsg msg = assembleCommon(context.getArticleMatchInfo(), context.getRepayPolicyUserInfo());
        msg.setApproverType(approverType);
        msg.setSpecialStatusCode(AuditStatusCode.NORMAL);
        msg.setAuditStatus(context.getAuditStatus());
        repayMqProducer.sendRepayAuditMonitorMsg(msg);
        return msg;
    }

    private RepayAuditMonitorMsg assembleCommon(ArticleMatchInfo articleMatchInfo, RepayPolicyUserInfo repayPolicyUserInfo) {
        RepayAuditMonitorMsg msg = new RepayAuditMonitorMsg();
        RepayAuditElementInfo repayAuditElementInfo = repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo();

        msg.setUid(repayPolicyUserInfo.getUid());
        msg.setBizSerial(repayPolicyUserInfo.getBizSerial());
        msg.setAuditBizType(AuditBizType.EARLY_SETTLE);
        msg.setPolicyMatchAction(articleMatchInfo.getPolicyMatchAction());
        msg.setRepayCategory(repayAuditElementInfo.getRepayCategory());
        msg.setRepayElementNo(repayAuditElementInfo.getRepayElementNo());
        return msg;
    }
}
