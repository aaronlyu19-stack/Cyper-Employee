package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 *  用于海尔还款成功后，更新金额和状态
 * Created by huangshimin on 2021-07-28.
 */
@Slf4j
@Service
public class RepayAsyncUpdatePlanProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 防止资方入账延迟，重试两次后去同步
        Integer executionHandledTimes = processContext.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), processContext.getFacts()) : processContext.getProcessInfo().getHandledTimes();

        if (executionHandledTimes < 1) {
            return createPausedProcessResult("Wait a moment");
        }

        String orderNo = repayTransBo.getOrderNo();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);

        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
        if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return createPausedProcessResult("查询资方还款计划出错");
        }

        updateRepayPlan(order, repayPlanStoreResult);

        // 二清还款计划 还款成功更新应还
        clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());

        return createSuccessProcessResult();
    }

    private void updateRepayPlan(StageOrder order, RepayPlanStoreResult repayPlanStoreResult) {

        List<StagePlan> localPlans = stagePlanService.getStagePlanByStageOrderNo(order.getStageOrderNo());

        List<RepayPlanStoreResult.RepayPlan> fundPlans = repayPlanStoreResult.getPlans();
        RepayPlanStoreResult.RepayPlan fundPlan;
        for (StagePlan localPlan : localPlans) {
            // TODO 针对分润的资方, 实际还款金额以同步分期计划返回的金额为准
            Optional<RepayPlanStoreResult.RepayPlan> fundRepayPlan = fundPlans.stream().filter(plan ->
                    plan.getStageNo().equals(localPlan.getStageNo()) && !StagePlanStatusEnum.PAY_OFF.name().equals(localPlan.getFundStatus()))
                    .findFirst();
            if (fundRepayPlan.isPresent()) {
                fundPlan = fundRepayPlan.get();
            } else {
                log.warn("本地还款计划与资方还款计划分期错误:{}", order.getStageOrderNo());
                continue;
            }

            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(localPlan.getId());
            if (BankPlanStatusEnum.PAY_OFF.equals(fundPlan.getCurrentStatus())) {
                updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                updatePlan.setHbRepaidTime(fundPlan.getRepaySuccessDate());
                updatePlan.setFundRepaidTime(fundPlan.getRepaySuccessDate());
            }

            BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
            bankStagePlanBo.setComponents(fundPlan.getComponents());
            bankStagePlanBo.setRealComponents(fundPlan.getRealComponents());
            updatePlan.setExtraParam(JSONObject.toJSONString(bankStagePlanBo));

            List<BankStagePlanBo.BalanceItem> realComponents = fundPlan.getRealComponents();

            Integer damageFee = realComponents.stream().filter(item -> ComponentsEnum.INTEREST.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer fee = realComponents.stream().filter(item -> ComponentsEnum.EARLY_SETTLE_FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer actualAmount = realComponents.stream().filter(item -> ComponentsEnum.AMOUNT.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer realPrincipal = realComponents.stream().filter(item -> ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer realInterest = realComponents.stream().filter(item -> ComponentsEnum.FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();


            updatePlan.setDamageFee(damageFee);
            // 结清手续费
            updatePlan.setFee(fee);
            // 已还金额
            updatePlan.setActualAmount(actualAmount);
            stagePlanService.updateStagePlanSelective(updatePlan);

            if (localPlan.getStageNo().equals(localPlan.getTotalStage()) && repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                updateOrder.setFundRepayTime(fundPlan.getRepaySuccessDate());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
