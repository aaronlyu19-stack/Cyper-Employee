package cn.caijiajia.repayfront.audit.service.middlewareproxy.bizflow;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.input.MgrAuditPolicyPostInput;
import cn.caijiajia.repayfront.audit.dto.repay.ArticleMatchInfo;
import cn.caijiajia.repayfront.audit.dto.repay.RepayPolicyUserInfo;
import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.service.mgr.process.dto.AuditPolicyUpdateBpmContext;
import cn.caijiajia.repayfront.audit.service.repay.process.dto.RepayAuditSubmitBpmContext;
import cn.caijiajia.repayfront.common.constant.BizFlowBizKeyConstant;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.middleware.bizflow.IRepayBizFlowClient;
import cn.caijiajia.repayfront.middleware.bizflow.constants.BizFlowKeyCode;
import cn.caijiajia.repayfront.middleware.bpm.dto.BpmSimpleForm;
import cn.caijiajia.repayfront.util.RepayPropertyValidator;
import com.google.common.collect.Maps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Service
public class RepayBizFlowHelper {

    @Autowired
    private IRepayBizFlowClient iRepayBizFlowClient;

    @Autowired
    private RepayPropertyValidator validator;

    @Autowired
    private ConfigsFunction configFunctions;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    public BizflowResp<AuditPolicyUpdateBpmContext> runAuditPolicyUpdate(MgrAuditPolicyPostInput input, BpmSimpleForm bpmSimpleForm, List<AuditPolicyArticleDbPost> dbPostList, String bizSerial) {
        AuditPolicyUpdateBpmContext context = new AuditPolicyUpdateBpmContext();
        context.setBpmSubmitContext(AuditPolicyUpdateBpmContext.BpmSubmitContext.builder()
            .bpmSimpleForm(bpmSimpleForm)
            .bizSerial(bizSerial)
            .uid(input.getUid())
            .build());
        context.setDbUpdateContext(AuditPolicyUpdateBpmContext.DbUpdateContext.builder()
            .policyMain(input.getPolicyMain())
            .dbPostList(dbPostList)
            .operator(input.getOperator())
            .build());

        //新流程
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.AUDIT_POLICY_UPDATE))
                .bizSerial(bizSerial)
                .facts(Maps.newHashMap())
                .build();
        return bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return context;
        }).getBizflowResp();
    }

    public BizflowResp<RepayAuditSubmitBpmContext> runRepayAuditSubmit(BpmSimpleForm bpmSimpleForm, ArticleMatchInfo articleMatchInfo, RepayPolicyUserInfo repayPolicyUserInfo) {

        RepayAuditSubmitBpmContext context = new RepayAuditSubmitBpmContext();
        context.setArticleMatchInfo(articleMatchInfo);
        context.setRepayPolicyUserInfo(repayPolicyUserInfo);
        context.setBpmSubmitContext(RepayAuditSubmitBpmContext.BpmSubmitContext.builder().bpmSimpleForm(bpmSimpleForm).build());
        context.setAuditSubmitTime(Date.from(Instant.now()));
        validator.validate(context);

        RepayAuditElementInfo auditElementInfo = repayPolicyUserInfo.getRepayElementInfo().getRepayAuditElementInfo();
        //新流程
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.REPAY_AUDIT_SUBMIT))
                .bizSerial(repayPolicyUserInfo.getBizSerial() + ":" + auditElementInfo.getRepayElementNo())
                .facts(Maps.newHashMap())
                .build();
        return bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> {
            return context;
        }).getBizflowResp();
    }

    public BizflowResp restoreAuditPolicyUpdate(String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(BizFlowKeyCode.AUDIT_POLICY_UPDATE.getBizKey());
        req.setBizSerial(bizSerial);
        if(configFunctions.checkManualNotifyFlow()){
            req.setBizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.AUDIT_POLICY_UPDATE));
            req.setIgnoreNextHandleTime(true);
            return runBizFlow(req);
        }
        return null;
    }

    public BizflowResp restoreRepayAuditSubmit(String bizSerial) {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(BizFlowKeyCode.REPAY_AUDIT_SUBMIT.getBizKey());
        req.setBizSerial(bizSerial);
        if(configFunctions.checkManualNotifyFlow()){
            req.setBizKey(configFunctions.getBizFlowBizkey(BizFlowBizKeyConstant.REPAY_AUDIT_SUBMIT));
            req.setIgnoreNextHandleTime(true);
            return runBizFlow(req);
        }
        return null;
    }

    private BizflowResp runBizFlow(BizFlowReq req) {
        return iRepayBizFlowClient.run(req);
    }
}
