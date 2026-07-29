package cn.caijiajia.repayfront.audit.service.repay.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstarctBizFlowProcess;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.producer.RepayAuditMonitorMsgHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.producer.RepayAuditResultMsgHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.audit.util.RepayAuditUtils;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.bizflow.AbstractRepayBizFlowProcess;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowProcessCode;
import cn.caijiajia.repayfront.middleware.bizflow.utils.RepayBizFlowUtils;
import cn.caijiajia.repayfront.middleware.bpm.IBpmClient;
import cn.caijiajia.repayfront.middleware.bpm.constants.BpmStatus;
import cn.caijiajia.repayfront.middleware.mq.producer.dto.RepayAuditMonitorMsg;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Slf4j
@Component(value = "rasBpmResult")
public class RepayAuditSubmitBpmResultProcess extends AbstractRepayBizFlowProcess<RepayAuditSubmitBpmContext> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Autowired
    private RepayAuditMonitorMsgHelper repayAuditMonitorMsgHelper;

    @Autowired
    private RepayAuditResultMsgHelper repayAuditResultMsgHelper;

    @Autowired
    private IBpmClient bpmClient;

    @Override
    protected ProcessResult dealProcess(RepayAuditSubmitBpmContext context) {
        RepayAuditSubmitBpmContext.BpmSubmitContext bpmSubmitContext = context.getBpmSubmitContext();
        Optional<AuditRecordPo> optional = auditRecordRepositoryProxy.selectByAuditSubmitNo(bpmSubmitContext.getAuditSubmitNo());
        if (!optional.isPresent()) {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_RECORD_NOT_FOUND, bpmSubmitContext.getAuditSubmitNo());
        }
        AuditRecordPo auditRecordPo = optional.get();
        context.setAuditStatus(auditRecordPo.getAuditStatus());

        if (RepayAuditUtils.isFinished(context.getAuditStatus())) {
            RepayAuditMonitorMsg msg = repayAuditMonitorMsgHelper.sendMsgForAuditFinished(context, auditRecordPo.getApproverType());
            repayAuditResultMsgHelper.sendMsgForAuditFinished(context, msg);
            LOGGER.info(LogPayLoad.of("还款审核BPM工单审批结束", bpmSubmitContext.getAuditSubmitNo()));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        if (Instant.now().isAfter(context.getAutoDealTime().toInstant())) {
            if (context.getArticleMatchInfo().getPolicyMatchAction() == PolicyMatchActionCode.MANUAL_AUDIT) {
                BpmStatus bpmStatus = bpmClient.repayAuditSubmitResult(bpmSubmitContext.getBpmOrderNo());
                LOGGER.error(null, "当前交易结果为：" + bpmStatus + "「" + bpmStatus.getCaption() + "」,但是却超时未获取到BPM结果，超时置失败");
                auditRecordRepositoryProxy.updateForTimeOutError(bpmSubmitContext.getAuditSubmitNo());
                RepayAuditMonitorMsg msg = repayAuditMonitorMsgHelper.sendMsgForTimeOutErrorAutoDealFinished(context);
                repayAuditResultMsgHelper.sendMsgForAuditFinished(context, msg);
            } else {
                auditRecordRepositoryProxy.updateForOverTime(bpmSubmitContext.getAuditSubmitNo(), calcPreMakeStatus(context.getArticleMatchInfo().getPolicyMatchAction()));
                RepayAuditMonitorMsg msg = repayAuditMonitorMsgHelper.sendMsgForOverTimeAutoDealFinished(context, calcPreMakeStatus(context.getArticleMatchInfo().getPolicyMatchAction()));
                repayAuditResultMsgHelper.sendMsgForAuditFinished(context, msg);
            }

            LOGGER.info(LogPayLoad.of("还款审核BPM工单超时结束", bpmSubmitContext.getAuditSubmitNo()));
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }
        return RepayBizFlowUtils.createPausedProcessResultWithContext("工单未审批结束:" + context.getArticleMatchInfo().getPolicyMatchAction().getCaption());
    }

    private AuditStatus calcPreMakeStatus(PolicyMatchActionCode policyMatchAction) {
        switch (policyMatchAction) {
            case AUTO_PASS:
                return AuditStatus.ACCEPTED;
            case AUTO_REJECTED:
                return AuditStatus.REJECTED;
            default:
                throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REQ_CHECK_TYPE_RANGE_ILLEGAL, policyMatchAction.getCaption());
        }

    }

    @Override
    protected BizFlowProcessCode processCode() {
        return BizFlowProcessCode.REPAY_AUDIT_BPM_RESULT;
    }

}
