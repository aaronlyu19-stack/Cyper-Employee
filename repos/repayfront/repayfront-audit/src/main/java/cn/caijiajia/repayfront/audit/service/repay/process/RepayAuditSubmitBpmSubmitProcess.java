package cn.caijiajia.repayfront.audit.service.repay.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstarctBizFlowProcess;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.producer.RepayAuditMonitorMsgHelper;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.constants.ErrorRspCode;
import cn.caijiajia.repayfront.middleware.bizflow.AbstractRepayBizFlowProcess;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowProcessCode;
import cn.caijiajia.repayfront.middleware.bpm.IBpmClient;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.po.AuditRecordPo;
import cn.caijiajia.repayfront.util.RepayExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Component(value = "rasBpmSubmit")
public class RepayAuditSubmitBpmSubmitProcess extends AbstractRepayBizFlowProcess<RepayAuditSubmitBpmContext> {

    private static final int EXPIRED_TIME = 60;

    @Autowired
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Autowired
    private IBpmClient bpmClient;

    @Autowired
    private RepayAuditMonitorMsgHelper repayAuditMonitorMsgHelper;

    @Autowired
    private ConfigsFunction configsFunction;

    @Override
    protected ProcessResult dealProcess(ProcessContext<RepayAuditSubmitBpmContext> context, RepayAuditSubmitBpmContext requestParam) {
        ArticleMatchInfo articleMatchInfo = requestParam.getArticleMatchInfo();
        RepayPolicyUserInfo repayPolicyUserInfo = requestParam.getRepayPolicyUserInfo();
        RepayAuditSubmitBpmContext.BpmSubmitContext bpmSubmitContext = requestParam.getBpmSubmitContext();
        requestParam.setAuditStatus(AuditStatus.AUDITING);

        if (articleMatchInfo.getPolicyMatchAction() == PolicyMatchActionCode.MANUAL_AUDIT) {
            auditing(context);
            if (bpmSubmitContext.getBpmOrderNo() == null) {
                ParameterThreadLocal.setUid(configsFunction.bpmSubmitSystemUid());
                ProcessInstanceResp bpmResp = bpmClient.repayAuditSubmit(bpmSubmitContext.getBpmSimpleForm(), bpmSubmitContext.getAuditSubmitNo());
                bpmSubmitContext.setBpmOrderNo(bpmResp.getOrderNo());
            }
            repayAuditMonitorMsgHelper.sendMsgForAuditSubmit(articleMatchInfo, repayPolicyUserInfo, requestParam.getAuditStatus());
            return AbstarctBizFlowProcess.createSuccessProcessResult();
        }

        if (articleMatchInfo.getHoldInterval() > 0) {
            return waiting(context, Date.from(Instant.now().plus(articleMatchInfo.getHoldInterval(), ChronoUnit.MINUTES)));
        }

        if (articleMatchInfo.getPolicyMatchAction() == PolicyMatchActionCode.AUTO_REJECTED) {
            return finished(context, AuditStatus.REJECTED);
        } else if (articleMatchInfo.getPolicyMatchAction() == PolicyMatchActionCode.AUTO_PASS) {
            return finished(context, AuditStatus.ACCEPTED);
        } else {
            throw RepayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCode.REPAY_AUDIT_POLICY_MATCH_RESULT_ERROR, JSON.toJSONString(articleMatchInfo));
        }
    }

    private void auditing(ProcessContext<RepayAuditSubmitBpmContext> context) {
        RepayAuditSubmitBpmContext requestParam = context.getRequestParam();
        RepayAuditSubmitBpmContext.BpmSubmitContext bpmSubmitContext = requestParam.getBpmSubmitContext();
        if (bpmSubmitContext.getAuditSubmitNo() == null) {
            AuditRecordPo recordPo = auditRecordRepositoryProxy.insertForManualAudit(requestParam.getRepayPolicyUserInfo(), requestParam.getArticleMatchInfo(), AuditStatus.AUDITING);
            bpmSubmitContext.setAuditSubmitNo(recordPo.getAuditSubmitNo());
        }
        requestParam.setAutoDealTime(Date.from(Instant.now().plus(EXPIRED_TIME, ChronoUnit.HOURS)));
        context.addFact("finished", false);
        requestParam.setAuditStatus(AuditStatus.AUDITING);
    }

    private ProcessResult waiting(ProcessContext<RepayAuditSubmitBpmContext> context, Date autoDealTime) {
        RepayAuditSubmitBpmContext requestParam = context.getRequestParam();
        RepayAuditSubmitBpmContext.BpmSubmitContext bpmSubmitContext = requestParam.getBpmSubmitContext();
        ArticleMatchInfo articleMatchInfo = requestParam.getArticleMatchInfo();
        if (bpmSubmitContext.getAuditSubmitNo() == null) {
            AuditRecordPo recordPo = auditRecordRepositoryProxy.insertForAutoDeal(requestParam.getRepayPolicyUserInfo(), articleMatchInfo, AuditStatus.AUDITING);
            bpmSubmitContext.setAuditSubmitNo(recordPo.getAuditSubmitNo());
        }
        requestParam.setAutoDealTime(autoDealTime);
        context.addFact("finished", false);
        requestParam.setAuditStatus(AuditStatus.AUDITING);
        repayAuditMonitorMsgHelper.sendMsgForAuditSubmit(requestParam.getArticleMatchInfo(), requestParam.getRepayPolicyUserInfo(), requestParam.getAuditStatus());
        return AbstarctBizFlowProcess.createSuccessProcessResult();
    }

    private ProcessResult finished(ProcessContext<RepayAuditSubmitBpmContext> context, AuditStatus status) {
        RepayAuditSubmitBpmContext requestParam = context.getRequestParam();
        RepayAuditSubmitBpmContext.BpmSubmitContext bpmSubmitContext = requestParam.getBpmSubmitContext();
        ArticleMatchInfo articleMatchInfo = requestParam.getArticleMatchInfo();
        if (bpmSubmitContext.getAuditSubmitNo() == null) {
            AuditRecordPo recordPo = auditRecordRepositoryProxy.insertForAutoDeal(requestParam.getRepayPolicyUserInfo(), articleMatchInfo, status);
            bpmSubmitContext.setAuditSubmitNo(recordPo.getAuditSubmitNo());
        }
        requestParam.setAutoDealTime(new Date());
        context.addFact("finished", true);
        requestParam.setAuditStatus(status);
        repayAuditMonitorMsgHelper.sendMsgForAuditSubmit(requestParam.getArticleMatchInfo(), requestParam.getRepayPolicyUserInfo(), requestParam.getAuditStatus());
        return AbstarctBizFlowProcess.createSuccessProcessResult();
    }

    @Override
    protected BizFlowProcessCode processCode() {
        return BizFlowProcessCode.REPAY_AUDIT_BPM_SUBMIT;
    }
}
