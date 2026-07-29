package cn.caijiajia.fundcore.service.standard.lend.focusloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.bo.common.QuotaHandleInfoBo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransBizTypeEnum;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.IQuotaHandleService;
import cn.caijiajia.fundcore.service.fundcore.lend.quota.QuotaHandleServiceFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardFundFlowControlProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;

/**
 * 小贷多主体放款申请单独节点
 *
 * @Author huangshimin
 * @Date 2024-10-17 15:10
 * @Version 1.0
 **/
@Slf4j
@Component
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_APPLY)
public class FundStandardXdOutLendApplyProcess extends AbstractStandardFundFlowControlProcess<LendTransBo> {

    @Autowired
    private StageService stageService;

    @Autowired
    private QuotaHandleServiceFactory quotaHandleServiceFactory;

    @Autowired
    private RedisSerivce redisService;


    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected Pair<FundTransBizTypeEnum, FundTransFLowStatusEnum> flowPhase() {
        return Pair.of(FundTransBizTypeEnum.LEND, FundTransFLowStatusEnum.START);
    }

    @Override
    protected FundTransFlowContext buildBeforeContext(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        FundTransFlowContext fundTransFlowContext = super.buildBeforeContext(processContext, lendTransBo);
        fundTransFlowContext.setBizNo(lendTransBo.getLendProcess().getApplyNo());
        return fundTransFlowContext;
    }

    /**
     * 额度支用（放款申请）
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        boolean fbpOrder = lendTransBo.getDataJson().containsKey("creditScene");

        LendForm lendForm = lendTransBo.getLendForm();

        String uid = lendForm.getUid();
        String orderNo = lendForm.getStageOrderNo();
        String bankSupport = lendForm.getBank();

        QuotaHandleResult result;

        StatusEnum status = StatusEnum.PROCESS;

        String applyNo = lendTransBo.getLendProcess().getApplyNo();


        try {
            // 优先删除缓存key
            if (StringUtils.isNotBlank(lendTransBo.getCreditAndLendPausedRedisKey())
                && redisService.hasKey(lendTransBo.getCreditAndLendPausedRedisKey())) {
                redisService.delete(new String[]{lendTransBo.getCreditAndLendPausedRedisKey()});
            }
            String pausedKey = redisService.setBizFlowPausedTime(lendTransBo.getCreditAndLendPausedRedisKey(), lendTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.LEND_QUERY.name());
            lendTransBo.setCreditAndLendPausedRedisKey(pausedKey);

            // 包含creditScene算是FBP订单
            if (fbpOrder) {
                stageService.saveTransSerialByBizSerialByFund(lendForm.getBizSerial(), applyNo, BankEnum.FOCUS_PETTY_LOAN.name(), processContext.getFacts());
            } else {
                stageService.saveTransSerialByBizSerial(lendForm.getBizSerial(), applyNo);
            }

            IQuotaHandleService quotaHandleService = quotaHandleServiceFactory.getService(bankSupport);
            Date lendApplyTime = new Date();
            QuotaHandleInfoBo quotaHandleInfoBo = QuotaHandleInfoBo.builder()
                    .applyNo(applyNo)
                    .orderNo(lendForm.getStageOrderNo())
                    .useAmt(lendForm.getAmount()).uid(uid).bank(bankSupport).dataJson(lendTransBo.getDataJson())
                    .entrustDt(lendTransBo.getLendProcess().getEntrustDt())
                    .creditApplyNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .transferReq(lendTransBo.getTransferSeq())
                    .creditContractInfo(lendTransBo.getCreditContractInfo())
                    .applyDt(lendApplyTime)
                    .lendProcessParam(lendTransBo.getLendProcess())
                    .maxFundInterestRate(lendTransBo.getMaxFundInterestRate())
                    .build();
            lendTransBo.getLendProcess().setLendApplyTime(lendApplyTime);


            // 额度支用
            result = quotaHandleService.handleQuota(lendForm, quotaHandleInfoBo);

            // 支用结果为null时，默认为处理中
            if (result == null) {
                result = QuotaHandleResult.builder()
                        .status(StatusEnum.PROCESS).orderNo(orderNo)
                        .applyNo(applyNo)
                        .build();
            }

            lendTransBo.getLendProcess().setLendResult(result);
            if (!Strings.isNullOrEmpty(result.getLoanNo())) {
                lendTransBo.getLendProcess().setLoanNo(result.getLoanNo());
                // FBP订单返回，直接用即可
                if (fbpOrder && StatusEnum.SUCCESS.equals(result.getStatus())) {
                    // 始终去查询结果
                    status = result.getStatus();
                }
            }

            // 资方放款申请的结果
            Optional.ofNullable(result.getRetCode()).ifPresent(code ->
                    processContext.addFact(DecisionInputConstant.FACT_CHECK_FUND_STANDARD_LEND_APPLY_RESULT_CODE, code));

        } catch (Exception e) {
            log.warn("用户放款申请异常，状态未明,uid={} orderNo={}", uid, orderNo, e);
        }

        // 始终去查询结果
        processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, status);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
