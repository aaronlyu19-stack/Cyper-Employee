package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit.cutline;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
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
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 数禾风控审核结果处理节点
 *
 * @author 付晓飞
 * @date 2022/11/23 3:27 下午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_THIRD_PARTY_RESULT)
public class BfLendApplyLendAuditThirdPartyResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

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
        if (lendApplyCutLineAuditCommonService.cutlineAuditOverTime(input, lendApplyBo, LoanAuditEnum.CUT_LINE_FUND_AUDIT)) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME, Boolean.TRUE);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME_PHASE, LoanAuditEnum.CUT_LINE_FUND_AUDIT);
            return createSuccessProcessResult();
        }
        // 1. 获取风控审核结果消息的审核结果
        bfLendApplyLendAuditFunctions.updateLoanAuditResultByMsgReceived(input, lendApplyBo, LendBizCacheEnum.LEND_AUDIT_THIRD_PARTY_RESULT, auditEnum());
        // 3. 风控审核状态解析（若消息结果不为终态，尝试通过接口获取）
        LoanAuditStatusEnum loanAuditStatusResult = lendApplyCutLineAuditCommonService.resolveLoanAuditStatus(loanAudit, () -> loanAuditResult(lendApplyBo, input), auditEnum());
        loanAudit.setAuditStatus(auditEnum(), loanAuditStatusResult);
        lendApplyBo.fetchLoanAudit().setAuditStatus(auditEnum(), loanAuditStatusResult);
        // 4. 审核结果处理
        if (loanAuditStatusResult == LoanAuditStatusEnum.PASS) {
            loanMapService.cutLineCutLendAuditThirdSuccess(input.getUid(), input.getBizSerial());
            passResultProcess(context);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS, Boolean.TRUE);
            return createSuccessProcessResult();
        }

        boolean orderOvertime = function.isOverTime(TradeUtils.nvl(lendApplyBo.fetchTime().getDoLendAuditTime(), lendApplyBo.fetchTime().getApplyTime()));
        if (loanAuditStatusResult == LoanAuditStatusEnum.REJECT ||
                loanAuditStatusResult == LoanAuditStatusEnum.FAIL ||
                orderOvertime) {
            loanMapService.cutLineCutLendAuditThirdFail(input.getUid(), input.getBizSerial());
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

    protected void passResultProcess(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        lendApplyBo.fetchLoanAudit().setLendResultType(LendResultType.COMMON);
        lendApplyBo.updateLendResultReason(auditEnum().getAuditedDes());
        facadeLendApplySpecialRepository.updateLendDataForAuditPassCutLine(context.getInput(), lendApplyBo, lendApplyBo.getLendResultReason());
        bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(context.getInput(), lendApplyBo, auditEnum());
    }

    protected void rejectResultProcess(LendApplyCommitContext context, boolean orderOvertime, LoanAuditStatusEnum loanAuditStatusResult) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.AUDITING);
        lendApplyBo.fetchTime().setLendAuditOvertime(orderOvertime);
        bfLendApplyLendAuditFunctions.assembleLendFailedReason(lendApplyBo, loanAuditStatusResult, orderOvertime, lendApplyBo.fetchLoanAudit().getAuditSubmitFailed(), auditEnum());
        bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(context.getInput(), lendApplyBo, auditEnum());
    }

    public LeLoanAuditResp loanAuditResult(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        QueryTradeReq queryTradeReq = lendApplyCutLineAuditCommonService.buildQueryTradeReq(input, lendApplyBo, userInfo);
        Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
        LELog.info(log, () -> LogPayLoadInvoke.of("fundLendAuditResult", queryTradeReq, queryResult));
        LeLoanAuditResp leLoanAuditResp = lendApplyCutLineAuditCommonService.resolveFundAuditResult(queryResult);
        lendApplyBo.setLendResultReason(leLoanAuditResp.getLoanAuditResp().getRefuseReason());
        if (leLoanAuditResp.getLoanAuditOuts() != null) {
            lendApplyBo.fetchLoanAudit().fetchExtendResult().putAll(leLoanAuditResp.getLoanAuditOuts());
        }
        return leLoanAuditResp;
    }


    public LoanAuditEnum auditEnum() {
        return LoanAuditEnum.CUT_LINE_FUND_AUDIT;
    }

}
