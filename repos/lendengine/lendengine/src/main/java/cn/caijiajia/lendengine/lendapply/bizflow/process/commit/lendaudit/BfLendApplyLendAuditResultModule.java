package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.constant.LendResultType;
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
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import cn.caijiajia.lendengine.safetyrpc.client.LoanAuditClient;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.verify.LendApplyVerifyService;
import cn.caijiajia.lendengine.verify.bo.VerifyResult;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.req.LoanAuditDto;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_RESULT)
public class BfLendApplyLendAuditResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LoanAuditClient loanAuditClient;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private LendengineFunctions function;

    @Autowired
    private BfLendApplyLendAuditFunctions bfLendApplyLendAuditFunctions;

    @Autowired
    private BfLendApplyLendAuditSubmitModule bfLendApplyLendAuditSubmitModule;

    @Autowired
    private LendApplyVerifyService lendApplyVerifyService;

    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private ILendApplyService lendApplyService;

    @Autowired
    private CreditAccountClient creditAccountClient;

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
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.LoanAudit loanAudit = lendApplyBo.fetchLoanAudit();

        // 1. 尝试从风控审核结果消息缓存中获取风控审核状态
        bfLendApplyLendAuditFunctions.updateLoanAuditResultByMsgReceived(input, loanAudit);
        try {
            // 2. 处理风控审核结果(如果消息中没有获取到，需要调用接口获取)
            resolveLoanAuditStatus(lendApplyBo, loanAudit, input);
        } catch (CjjClientException e) {
            // 获取结果为空时进行再提交审核的补偿
            if (!loanAudit.isReLoanAuditSubmitV2()) {
                LELog.warn(log, null, () -> LogPayLoad.of("获取风控审核结果为空，进行再次提交审核补偿", lendApplyBo.getStageOrderNo()));
                reLoanAuditSubmitV2(lendApplyBo, input);
                loanAudit.setReLoanAuditSubmitV2(true);
                // 需要保存请求数据，设为暂停且保存数据
                return createPausedProcessResult(e.getMessage(), true);
            }
            throw e;
        }

        // 3. 降额通过校验处理(如果校验拦截，会修改风险审核状态，从通过改为拒绝)
        reduceLendVerifyProcess(context, loanAudit);

        LoanAuditStatusEnum loanAuditStatusResult = loanAudit.getLoanAuditStatus();

        // 4. 审核结果处理
        // 4-1. 审核通过
        if (loanAuditStatusResult == LoanAuditStatusEnum.PASS) {
            bfLendApplyLendAuditFunctions.noticeFundAuditResult(input, lendApplyBo, loanAuditStatusResult);

            // 4-1.1. 如果有降额标识，进行降额处理
            if (Boolean.TRUE.equals(loanAudit.getReduceLend())) {
                reduceLendProcess(context, loanAudit);
            }
            context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.COMMON);
            lendApplyBo.updateLendResultReason("风控审核通过");
            facadeLendApplySpecialRepository.updateLendDataForAuditPass(input, lendRecordData, lendApplyBo.getLendResultReason());
            bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(input, lendApplyBo);
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.LOAN_AUDIT_SUCCESS, Boolean.TRUE);
            return createSuccessProcessResult();
        }

        boolean orderOvertime = function.isOverTime(TradeUtils.nvl(lendApplyBo.fetchTime().getDoLendAuditTime(), lendApplyBo.fetchTime().getApplyTime()));
        if (loanAuditStatusResult == LoanAuditStatusEnum.REJECT ||
                loanAuditStatusResult == LoanAuditStatusEnum.FAIL ||
                orderOvertime) {

            bfLendApplyLendAuditFunctions.noticeFundAuditResult(input, lendApplyBo, loanAuditStatusResult);
            loanMapService.loanAuditQuit(input.getUid(), input.getBizSerial(), loanAudit.getRejectSource());
            context.getLendApplyBo().fetchLoanAudit().setLendResultType(LendResultType.AUDITING);
            lendApplyBo.fetchTime().setLendAuditOvertime(orderOvertime);
            bfLendApplyLendAuditFunctions.assembleLendFailedReason(lendApplyBo, loanAuditStatusResult, orderOvertime, loanAudit.getAuditSubmitFailed());
            bfLendApplyLendAuditFunctions.sendAuditResultMonitorMsg(input, lendApplyBo);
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
     * 解析风控审核状态
     *
     * @param lendApplyBo
     * @param loanAudit
     * @param input
     */
    private void resolveLoanAuditStatus(LendApplyBo lendApplyBo, LendApplyBo.LoanAudit loanAudit, LendApplyCommitInput input) {
        LoanAuditStatusEnum loanAuditStatus = loanAudit.fetchAuditStatusBeforeDockingLend();
        if (loanAuditStatus == LoanAuditStatusEnum.PASS || loanAuditStatus == LoanAuditStatusEnum.REJECT || loanAuditStatus == LoanAuditStatusEnum.FAIL) {
            return;
        }
        if (BooleanUtils.isTrue(loanAudit.getMsgValid())) {
            loanAudit.setMsgValid(Boolean.FALSE);
            return;
        }
        loanAuditStatus = loanAuditClient.loanAuditResult(lendApplyBo.getStageOrderNo());
        // 获取风控审核扩展信息 (如果风控审核成功才会去查扩展信息)
        bfLendApplyLendAuditFunctions.updateLoanAuditExtendFromRealRisk(lendApplyBo.getStageOrderNo(), loanAudit);
        loanAudit.setLoanAuditStatus(loanAuditStatus);
    }

    /**
     * 风控审核提交补偿
     *
     * @param lendApplyBo
     * @param input
     */
    private void reLoanAuditSubmitV2(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        CardBo lendCardBo = bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        LoanAuditDto loanAuditDto = bfLendApplyLendAuditSubmitModule.buildLoanAuditDto(input, lendApplyBo, lendCardBo, userInfo);
        loanAuditClient.loanAuditSubmitV2(loanAuditDto, lendApplyBo.getRequestParam(),
                bfLendApplyLendAuditSubmitModule.calcLoanAuditTypeEnum(lendApplyBo),
                LendSourceService.transferToAlias(lendApplyBo.getLendSource()),
                false);
    }

    /**
     * 降额借款解析处理
     * 风险审核通过时，如果有降额通过标识，需要做校验拦截，
     * 若不通过校验，设置风控结果为审核拒绝
     * 若通过校验，取消上次锁额，做新借款金额的锁额，若锁额失败，将状态置为失败，返回
     *
     * @param context   上下文
     * @param loanAudit 借款审核结果
     */
    private void reduceLendVerifyProcess(LendApplyCommitContext context, LendApplyBo.LoanAudit loanAudit) {
        // 风控审核通过时，且有降额通过标识
        if (loanAudit.getLoanAuditStatus() == LoanAuditStatusEnum.PASS && Boolean.TRUE.equals(loanAudit.getReduceLend())) {
            // 1. 降额通过校验
            VerifyResult verifyResult = lendApplyVerifyService.reduceLendVerify(context);
            if (!verifyResult.isPass()) {
                LELog.warn(log, null, () -> LogPayLoad.of("「降额通过」校验不通过", verifyResult, loanAudit));
                loanAudit.setLoanAuditStatus(LoanAuditStatusEnum.REJECT);
                context.getLendApplyBo().setLendResultReason(verifyResult.getReason());
                return;
            }
            LendApplyCommitInput input = context.getInput();
            LendApplyBo lendApplyBo = context.getLendApplyBo();
            // 2. 取消原借款金额的锁额
            creditAccountClient.deductAvailableLimitCancel(lendApplyBo.getAccount().getDeductLimitSerial(), input.getUid());
            loanMapService.cancelDeductAvailableLimit(input.getUid(), lendApplyBo.getParentBizSerial(), LoanServiceMapLeSceneEnum.REDUCE_LEND_SCENE.getCode());
            // 3. 做新借款金额的锁额
            lendApplyBo.getAccount().setDeductLimitSerial(UUID.randomUUID().toString());
            try {
                creditAccountClient.accountLimitTry(lendApplyBo, input, LoanServiceMapLeSceneEnum.REDUCE_LEND_SCENE, lendApplyBo.fetchLoanAudit().getLendAmountAfterReduce());
            } catch (Exception e) {
                String errorMsg = LeBizUtils.parseRealErrorMessage(e.getMessage());
                LELog.warn(log, null, () -> LogPayLoad.of("「降额通过」校验不通过", errorMsg, loanAudit));
                loanAudit.setLoanAuditStatus(LoanAuditStatusEnum.REJECT);
                // 设置锁额异常描述
                String[] split = StringUtils.split(errorMsg, ",");
                String desc = (split != null && split.length > 0) ? split[0] : "";
                context.getLendApplyBo().setLendResultReason("「降额通过」锁额异常:" + desc);
            }
        }
    }

    /**
     * 降额通过处理
     * 1. 修改订单借款借款金额为目标金额
     * 2. 保存降额通过标识
     * 3. 数据库记录降额日志(记录原金额、目标金额)
     * 4. 有优惠券, 优惠券试算券后利率, 更新券后利率, 数据库记录券后利率变更日志(原利率、降额通过后利率)
     *
     * @param context   上下文
     * @param loanAudit 借款审核结果
     */
    private void reduceLendProcess(LendApplyCommitContext context, LendApplyBo.LoanAudit loanAudit) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 修改订单借款借款金额为目标金额
        loanMapService.reduceLendUpdateAmount(input.getUid(), lendApplyBo.getParentBizSerial());
        lendApplyBo.getExtField().put("applyPrincipal", input.getLendAmount());
        facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(input.getBizSerial(), context.getLendApplyBo().getExtField());
        lendApplyBo.getAmount().setLendAmount(loanAudit.getLendAmountAfterReduce());
        lendApplyBo.getAmount().setApplyPrincipal(input.getLendAmount());
        lendApplyService.updateLendAmount(lendApplyBo.getStageOrderNo(), lendApplyBo.getAmount().getLendAmount());
        // 2. 添加 降额借款 标识
        context.getInput().setBizTypeTag(BizTypeTagCode.addReduceLend(context.getInput().getBizTypeTag()));
        lendApplyService.updateBizTypeTag(lendApplyBo.getStageOrderNo(), context.getInput().getBizTypeTag());
        // 3. 数据库记录降额日志(记录原金额、目标金额)
        lendEngineLogSupport.saveLendAmountUpdate(lendApplyBo.getLendApplyNo(), lendApplyBo.getAmount().getApplyPrincipal(), lendApplyBo.getAmount().getLendAmount());
        // 6. 刷新券后利率
        bfBizResolverFactory.resolve(input.getBizType()).refreshActualAnnualFeeRate(input, lendApplyBo);
    }


}
