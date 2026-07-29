package cn.caijiajia.fundcore.service.standard.repay.bank.msfund;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.RepayTrialCustomFactory;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_TRIAL_AMOUNT_CHECK;

/**
 * 还款试算
 *
 * @author liuchenglong
 * @date 2021/12/29 下午3:48
 */
@Slf4j
@Service
public class FundStandardOutMsFundRepayTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    private static final String REPAY_TRIAL_MSG = "试算失败，重新试算";

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private RepayTrialCustomFactory repayTrialCustomFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {

            RepayReq repayReq = repayTransBo.getRepayReq();
            List<Integer> stageNos = repayReq.getStagePlans().stream()
                    .map(RepayReq.StagePlanBo::getStage)
                    .collect(Collectors.toList());
            Collections.sort(stageNos);
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), stageNos);
            repayTransBo.setStagePlans(stagePlans);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));

            RepayTrialResp repayTrialResp = null;
            if(repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())){
                 repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(),
                            TransCodeEnum.REPAY_TRIAL,
                            JSON.toJSONString(repayTransBo),
                            RepayTrialResp.class);
                return Objects.nonNull(repayTrialResp) ? checkRepayTrialStatus(repayTransBo, repayTrialResp, processContext) : createPausedProcessResult(REPAY_TRIAL_MSG);
            }
                //还款计划
                RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);
                if(Objects.isNull(repayPlanStoreResult)
                        || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())){
                    return createPausedProcessResult(REPAY_TRIAL_MSG);
                }
                List<RepayPlanStoreResult.RepayPlan> repayPlans = repayPlanStoreResult.getPlans();
                RepayPlanStoreResult.RepayPlan repayPlan = repayPlans.stream().filter(o->o.getStageNo() .equals(stageNos.get(0))).collect(Collectors.toList()).get(0);
                repayTrialResp = RepayTrialResp.builder().trialAmount(new BigDecimal(repayPlan.getRemainAmount()))
                        .status(repayPlanStoreResult.getStatus())
                        .principal(new BigDecimal(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("PRINCIPAL")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                        .interest(new BigDecimal(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("FEE")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                        .penaltyInterest(new BigDecimal(repayPlan.getOweComponents().stream().filter(o->o.getType().equals("INTEREST")).findFirst().orElse(new BankStagePlanBo.BalanceItem()).getAmount()))
                        .totalAmt(new BigDecimal(repayPlan.getRemainAmount()))
                        .retMsg(repayPlanStoreResult.getRetMsg())
                        .build();

            return Objects.nonNull(repayTrialResp) ? checkRepayTrialStatus(repayTransBo, repayTrialResp, processContext) : createPausedProcessResult(REPAY_TRIAL_MSG);
        } catch (Exception e) {
            log.warn("还款试算异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款试算异常");
        }
    }

    private ProcessResult repayTrialFailCheckResp(RepayTransBo repayTransBo,
                                                  ProcessContext<RepayTransBo> processContext,
                                                  Map<String, Object> extraParam) {
        RepayResult result = RepayResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg(String.valueOf(extraParam.get(FACT_TRIAL_AMOUNT_CHECK)))
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }

    private ProcessResult checkRepayTrialStatus(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp, ProcessContext<RepayTransBo> processContext) {
        ProcessResult processResult = createSuccessProcessResult();
        if (!Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            processResult = createPausedProcessResult(REPAY_TRIAL_MSG);
            if (configs.getRepayTrialFailFund().contains(repayTransBo.getBank()) && Objects.equals(StatusEnum.FAIL, repayTrialResp.getStatus())) {
                RepayResult result = RepayResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg(repayTrialResp.getRetMsg())
                        .build();
                repayTransBo.setRepayResult(result);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
                processResult = createSuccessProcessResult();
            }
        }

        // 对于灵活还款，且是逾期还款，需要判断试算返回的应还 与 传入金额，判断是逾期全额 还是 部分还款
        //if (repayTransBo.getAmount() != null && repayTrialResp.getTrialAmount() != null
        //        && RepaymentTypeEnum.OVERDUE_REPAY.equals(repayTransBo.getRepaymentType())
        //        && new BigDecimal(repayTransBo.getAmount().toString()).compareTo(repayTrialResp.getTrialAmount()) < 0) {
        //    repayTransBo.setRepaymentType(RepaymentTypeEnum.OVERDUE_PART_REPAY);
        //}

        repayTransBo.setRepayTrialResp(repayTrialResp);

        //Integer originRepayAmount = repayTransBo.getAmount();
        repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);

        // 灵活还款中的 逾期部分还款金额，不以资方试算返回为准
        //if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) && RepaymentTypeEnum.OVERDUE_PART_REPAY.name().equals(repayTransBo.getRepaymentType().name())) {
        //    repayTransBo.setRepayTrialResp(null);
        //    repayTransBo.setAmount(originRepayAmount);
        //}
        return processResult;

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
