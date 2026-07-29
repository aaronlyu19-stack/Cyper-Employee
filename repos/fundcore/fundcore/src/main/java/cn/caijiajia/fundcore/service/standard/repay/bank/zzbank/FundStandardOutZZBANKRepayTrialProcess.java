package cn.caijiajia.fundcore.service.standard.repay.bank.zzbank;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.interest.accrual.InterestAccrualService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 郑州银行个性化试算
 *
 * 试算逻辑：
 * 1. 提前结清：试算金��� = 当前期累计计提利息（到当日）+ 剩余未还本金
 * 2. 正常还款：试算金额 = 当期本金 + 当期利息
 *
 * @author huchen
 * @date 2026/01/06
 */
@Service
@Slf4j
public class FundStandardOutZZBANKRepayTrialProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    private static final String REPAY_TRIAL_MSG = "试算失败，重新试算";

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private Configs configs;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private InterestAccrualService interestAccrualService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayReq repayReq = repayTransBo.getRepayReq();
            List<Integer> stageNos = repayReq.getStagePlans().stream()
                    .map(RepayReq.StagePlanBo::getStage).sorted().collect(Collectors.toList());
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), stageNos);
            repayTransBo.setStagePlans(stagePlans);
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY_TRIAL));

            RepayTrialResp repayTrialResp;

            // 提前结清场景：使用应计利息 + 剩余本金计算
            if(repayTransBo.getResultMap().containsKey(RepayCheckEnum.SETTLE_ADVANCE.toString())){
                repayTrialResp = calculateSettleAdvanceTrial(repayReq.getOrderNo(), stageNos, stagePlans);
                return Objects.nonNull(repayTrialResp) ? checkRepayTrialStatus(repayTransBo, repayTrialResp, processContext) : createPausedProcessResult(REPAY_TRIAL_MSG);
            }

            // 正常还款场景：取当期本金 + 当期利息
            repayTrialResp = calculateNormalRepayTrial(stageNos, stagePlans);

            return Objects.nonNull(repayTrialResp) ? checkRepayTrialStatus(repayTransBo, repayTrialResp, processContext) : createPausedProcessResult(REPAY_TRIAL_MSG);
        } catch (Exception e) {
            log.warn("还款试算异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款试算异常");
        }
    }

    /**
     * 计算提前结清试算金额
     * 试算金额 = 当前期累计计提利息（到当日）+ 剩余未还本金
     *
     * @param orderNo 订单号
     * @param stageNos 期数列表
     * @param stagePlans 分期计划列表
     * @return 试算响应
     */
    private RepayTrialResp calculateSettleAdvanceTrial(String orderNo, List<Integer> stageNos, List<StagePlan> stagePlans) {
        // 1. 获取当前期（第一期）
        Integer currentStageNo = stageNos.get(0);
        StagePlan currentStagePlan = stagePlans.stream()
                .filter(plan -> plan.getStageNo().equals(currentStageNo))
                .findFirst()
                .orElse(null);

        if (currentStagePlan == null) {
            log.warn("未找到当前期分期计划, orderNo={}, stageNo={}", orderNo, currentStageNo);
            return null;
        }

        // 2. 获取当前期累计计提利息（单位：分）
        Integer accumulatedInterest = interestAccrualService.getAccumulatedInterest(orderNo, currentStageNo);

        // 3. 获取剩余未还本金（单位：分）
        Integer remainingPrincipal = calculateRemainingPrincipal(stagePlans);

        // 4. 计算试算金额（单位：分）
        int trialAmount = accumulatedInterest + remainingPrincipal;

        log.info("郑州银行提前结清试算, orderNo={}, stageNo={}, 累计利息（分）={}, 剩余本金（分）={}, 试算金额（分）={}", orderNo, currentStageNo, accumulatedInterest, remainingPrincipal, trialAmount);

        // 5. 构建试算响应
        return RepayTrialResp.builder()
                .trialAmount(new BigDecimal(trialAmount))
                .status(StatusEnum.SUCCESS)
                .principal(new BigDecimal(remainingPrincipal))
                .interest(new BigDecimal(accumulatedInterest))
                .penaltyInterest(BigDecimal.ZERO)
                .totalAmt(new BigDecimal(trialAmount))
                .retMsg("提前结清试算成功")
                .build();
    }

    /**
     * 计算正常还款试算金额
     * 试算金额 = 当期本金 + 当期利息
     *
     * @param stageNos 期数列表
     * @param stagePlans 分期计划列表
     * @return 试算响应
     */
    private RepayTrialResp calculateNormalRepayTrial(List<Integer> stageNos, List<StagePlan> stagePlans) {
        // 1. 获取当期（第一期）
        Integer currentStageNo = stageNos.get(0);
        StagePlan currentStagePlan = stagePlans.stream()
                .filter(plan -> plan.getStageNo().equals(currentStageNo))
                .findFirst()
                .orElse(null);

        if (currentStagePlan == null) {
            log.warn("未找到当期分期计划, stageNo={}", currentStageNo);
            return null;
        }

        // 2. 获取当期本金和利息（单位：分）
        Integer principal = currentStagePlan.getPrincipal() != null ? currentStagePlan.getPrincipal() : 0;
        Integer interest = currentStagePlan.getInterest() != null ? currentStagePlan.getInterest() : 0;

        // 3. 计算试算金额（单位：分）
        int trialAmount = principal + interest;


        // 4. 构建试算响应
        return RepayTrialResp.builder()
                .trialAmount(new BigDecimal(trialAmount))
                .status(StatusEnum.SUCCESS)
                .principal(new BigDecimal(principal))
                .interest(new BigDecimal(interest))
                .penaltyInterest(BigDecimal.ZERO)
                .totalAmt(new BigDecimal(trialAmount))
                .retMsg("正常还款试算成功")
                .build();
    }

    /**
     * 检查试算状态并处理
     *
     * @param repayTransBo 还款交易对象
     * @param repayTrialResp 试算响应
     * @param processContext 流程上下文
     * @return 流程结果
     */
    private ProcessResult checkRepayTrialStatus(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp, ProcessContext<RepayTransBo> processContext) {
        ProcessResult processResult = createSuccessProcessResult();

        // 试算失败处理
        if (!Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            processResult = createPausedProcessResult(REPAY_TRIAL_MSG);

            // 如果配置了试算失败直接返回失败的资方，且试算状态为失败，则设置还款失败
            if (configs.getRepayTrialFailFund().contains(repayTransBo.getBank())
                    && Objects.equals(StatusEnum.FAIL, repayTrialResp.getStatus())) {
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

        // 设置试算响应和还款金额
        repayTransBo.setRepayTrialResp(repayTrialResp);
        repayTransBo.setAmount(repayTrialResp.getTrialAmount() != null ? repayTrialResp.getTrialAmount().intValue() : null);

        return processResult;
    }

    /**
     * 计算剩余未还本金
     * 累加所有待还款期数的本金
     *
     * @param stagePlans 分期计划列表
     * @return 剩余未还本金（单位：分）
     */
    private Integer calculateRemainingPrincipal(List<StagePlan> stagePlans) {
        if (CollectionUtils.isEmpty(stagePlans)) {
            return 0;
        }

        return stagePlans.stream()
                .map(StagePlan::getPrincipal)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
