package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendResultType;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.service.BfLendApplyLendAuditFunctions;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.cutline.LendApplyCutLineAuditCommonService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.safetyrpc.client.CutLineLoanAuditClient;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.riskbizcore.common.constant.ExecuteModeEnum;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 数禾风控审核结果处理节点
 *
 * @author 付晓飞
 * @date 2022/11/23 3:27 下午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_INNER_RESULT)
public class BfLendApplyLendAuditInnerResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;

    @Autowired
    private CutLineLoanAuditClient cutLineLoanAuditClient;

    @Autowired
    private LendengineFunctions function;

    @Autowired
    private LendApplyCutLineAuditCommonService lendApplyCutLineAuditCommonService;

    @Autowired
    private LoanMapService loanMapService;

    /**
     * 设计要点：
     * 1. 审核提交后，同步调用该节点时，不查询审核结果
     * 2. 风控审核结果消息同步触发执行该节点时，不查询审核结果
     * 3. 其他情况必须均查询审核结果
     */
    @Override
    @SuppressWarnings("DuplicatedCode")
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {

        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();
        // 前置校验：风控审核是否超时
        if (lendApplyCutLineAuditCommonService.cutlineAuditOverTime(input, lendApplyBo, LoanAuditEnum.CUT_LINE_INNER_AUDIT)) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME, Boolean.TRUE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME_PHASE, LoanAuditEnum.CUT_LINE_INNER_AUDIT);
            return createSuccessProcessResult();
        }
        // 1. 获取风控审核结果消息的审核结果
        bfLendApplyLendAuditFunctions.updateLoanAuditResultByMsgReceived(input, lendApplyBo, LendBizCacheEnum.LEND_AUDIT_INNER_RESULT, auditEnum());
        // 3. 风控审核状态解析（若消息结果不为终态，尝试通过接口获取）
        LoanAuditStatusEnum loanAuditStatusResult;
        try {
            loanAuditStatusResult = lendApplyCutLineAuditCommonService.resolveLoanAuditStatus(loanAudit, () -> loanAuditResult(lendApplyBo, input), auditEnum());
        } catch (CjjClientException e) {
            // 获取结果为空时进行再提交审核的补偿
            if (!loanAudit.isReLoanAuditSubmitV2()) {
                LELog.warn(log, null, () -> LogPayLoad.of("获取风控审核结果为空，进行再次提交审核补偿", lendApplyBo.getStageOrderNo()));
                reLoanAuditSubmit(lendApplyBo, input);
                loanAudit.setReLoanAuditSubmitV2(true);
                // 需要保存请求数据，设为暂停且保存数据
                return createPausedProcessResult(e.getMessage(), true);
            }
            throw e;
        }
        loanAudit.setAuditStatus(auditEnum(), loanAuditStatusResult);

        // 4. 审核结果处理
        if (loanAuditStatusResult == LoanAuditStatusEnum.PASS) {
            loanMapService.cutLineLendAuditSecondSuccess(input.getUid(), input.getBizSerial());
            passResultProcess(context);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_INNER_SUCCESS, Boolean.TRUE);
            return createSuccessProcessResult();
        }
        boolean orderOvertime = function.isOverTime(TradeUtils.nvl(lendApplyBo.fetchTime().getDoLendAuditTime(), lendApplyBo.fetchTime().getApplyTime()));
        if (loanAuditStatusResult == LoanAuditStatusEnum.REJECT ||
                loanAuditStatusResult == LoanAuditStatusEnum.FAIL ||
                orderOvertime) {
            loanMapService.cutLineLendAuditSecondFail(input.getUid(), input.getBizSerial());
            rejectResultProcess(context, orderOvertime, loanAuditStatusResult);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS, Boolean.FALSE);
            return createSuccessProcessResult();
        }

        if (loanAuditStatusResult == LoanAuditStatusEnum.AUDIT ||
                loanAuditStatusResult == LoanAuditStatusEnum.MANUAL) {
            context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.AUDITING);
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS);
            return createPausedProcessResult("借款审核中");
        }

        context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.NONE);
        LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.LOAN_AUDIT_RESULT_ERROR.getMsg(), loanAuditStatusResult));
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS);
        return createPausedProcessResult("借款审核状态：" + loanAuditStatusResult);
    }

    /**
     * 审核通过处理
     *
     * @param context
     */
    protected void passResultProcess(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchLoanAudit().setLendResultType(LendResultType.COMMON);
        lendApplyBo.updateLendResultReason(auditEnum().getAuditedDes());
        facadeLendApplySpecialRepository.updateLendDataForAuditing(context.getInput(), lendApplyBo.fetchLendRecordDataBo(), lendApplyBo.getLendResultReason());
    }

    /**
     * 审核拒绝处理
     *
     * @param context
     * @param orderOvertime
     * @param loanAuditStatusResult
     */
    protected void rejectResultProcess(LendApplyCommitContext context, boolean orderOvertime, LoanAuditStatusEnum loanAuditStatusResult) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.AUDITING);
        lendApplyBo.fetchTime().setLendAuditOvertime(orderOvertime);
        bfLendApplyLendAuditFunctions.assembleLendFailedReason(lendApplyBo, loanAuditStatusResult, orderOvertime, lendApplyBo.fetchLoanAudit().getAuditSubmitFailed(), auditEnum());
        bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(context.getInput(), lendApplyBo, auditEnum());
    }

    /**
     * 审核结果获取
     *
     * @param lendApplyBo
     * @param input
     * @return
     */
    public LeLoanAuditResp loanAuditResult(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LeLoanAuditResp leLoanAuditResp = cutLineLoanAuditClient.loanAuditInnerResult(lendApplyBo, input.getUid());
        lendApplyBo.setLendResultReason(leLoanAuditResp.getLoanAuditResp().getRefuseReason());
        lendApplyBo.fetchCutLineInfo().setCutLineCreditParam(leLoanAuditResp.getLoanAuditOuts());
        return leLoanAuditResp;
    }

    public LoanAuditEnum auditEnum() {
        return LoanAuditEnum.CUT_LINE_INNER_AUDIT;
    }

    /**
     * 审核请求补偿
     *
     * @param lendApplyBo
     * @param input
     */
    public void reLoanAuditSubmit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        CardBo lendCardBo = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        LoanAuditReq loanAuditReq = lendApplyCutLineAuditCommonService.buildInnerLoanAuditReq(input, lendApplyBo, lendCardBo, userInfo, ExecuteModeEnum.NORMAL);
        cutLineLoanAuditClient.loanAuditInnerSubmit(loanAuditReq, false);
    }
}
