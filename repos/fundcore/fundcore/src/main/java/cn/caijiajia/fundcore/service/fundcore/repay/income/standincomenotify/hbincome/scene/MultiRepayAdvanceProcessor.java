package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene;

import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomeHoldRuleModule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.constant.HoldEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeChecker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.insure.common.constant.StageOrderStatus.PAY_OFF;

/**
 * 提前还多期hold账
 * <p>
 * 包含提前还多期hold账和提前还下期（跨期）hold账。
 * <p>
 * 重资产助贷类资方一般提前还多期不推送资方，勾选”hold账“；
 */
@Slf4j
@Service
public class MultiRepayAdvanceProcessor implements HbIncomeSceneProcessor {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private StandIncomeChecker standIncomeChecker;

    /**
     * 提前还多期
     *
     * @param context
     */
    @Override
    public void hand(StandIncomeNotifyContext context) {

        IncomeNotify incomeNotify = context.getIncomeNotify();
        if (CollectionUtils.isEmpty(context.getStageIncomeBos())) {
            return;
        }
        Map<Integer, StagePlan> stagePlanMap = context.getStage2PlanMap();
        List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());
        Map<Integer, StagePlan> integerStagePlanMap = stagePlanByStageOrderNo.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));

        // ========================== 1.更新分期 ==========================
        List<StagePlan> updatePlanList = new ArrayList<>();
        for (int i = 0; i < context.getStageIncomeBos().size(); i++) {
            StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo = context.getStageIncomeBos().get(i);
            StagePlan stagePlan = stagePlanMap.get(stageIncomePlanBo.getNotifyPlan().getStageNo());
            StagePlan updatePlan = new StagePlan();

            if (Objects.isNull(stagePlan) || Objects.equals(stagePlan.getHbStatus(), PAY_OFF.name())) {
                continue;
            }

            if (stageIncomePlanBo.getIncomeSceneType().equals(StandIncomeSceneType.NORMAL_PAY_OFF)) {
                updatePlan.setId(stagePlan.getId());
                updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                updatePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
                updatePlanList.add(updatePlan);
            }

            // 如果提前还多期hold账，提前还单期不hold账，这边判断一下，需排除首期，后续期次hold账
            // 还需要判断下是否在上一期的账单日内提前还，这种默认不支持
            FundIncomeHoldRuleModule fundIncomeHoldRuleModule = context.getFundConfigFundRepayRule().getFundIncomeHoldRuleModule();
            if (HoldEnum.UN_HOLD.name().equals(fundIncomeHoldRuleModule.getWhetherHoldRepayAdvance())
                    && i == 0
                    && !standIncomeChecker.checkInterTemporalRepayAdvance(stagePlan, integerStagePlanMap.get(stagePlan.getStageNo() - 1))) {
                continue;
            }

            // 后续应推送日期为本期还款日
            if (HoldEnum.HOLD.name().equals(fundIncomeHoldRuleModule.getWhetherHoldEarlyRepayMultiPeriod())) {
                RepayCheckEnum repayCheckEnum = context.getSceneType().contains(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF) ? RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE : RepayCheckEnum.REPAY_ADVANCE;
                String duePushDate = HoldEnum.UN_HOLD.name().equals(fundIncomeHoldRuleModule.getWhetherHoldRepayAdvance()) ? DateUtils.dateToString(DateUtils.addDay(integerStagePlanMap.get(stagePlan.getStageNo() - 1).getRepayDate(), 1), DateStyle.YYYY_MM_DD) : DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD);
                updatePlan.setId(stagePlan.getId());
                updatePlan.setHbPreStatus(repayCheckEnum.name());
                updatePlanList.add(updatePlan);
                stageIncomePlanBo.setHold(true);
                stageIncomePlanBo.setInterTemporalFlag(true);
                stageIncomePlanBo.setDuePushDate(duePushDate);
            }
        }

        updatePlanList.forEach(stagePlanService::updateStagePlanSelective);

        // ========================== 2.更新订单 ==========================
        StageOrder order = context.getStageOrder();
        if (!Objects.equals(order.getHbStatus(), StageOrderStatus.PAY_OFF.name())) {
            if (!stagePlanService.isStagePlanHbPayOff(order.getStageOrderNo())) {
                return;
            }
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);

            Optional.ofNullable(updateOrder.getHbStatus()).ifPresent(v -> order.setHbStatus(v));
            Optional.ofNullable(updateOrder.getSettleUpAt()).ifPresent(v -> order.setSettleUpAt(v));

        }
    }

    /**
     * 1.再灰度内
     * 2.提前还多期需要hold账
     * 3.包含最后一期的还款，为结清不符合场景
     * 4.入账期次 > 1
     *
     * @param context
     * @return
     */
    @Override
    public boolean support(StandIncomeNotifyContext context) {
        if (context.getStageIncomeBos().size() > 1 && context.isFundConfigCheckFlag()
                && HoldEnum.HOLD.name().equals(context.getFundConfigFundRepayRule().getFundIncomeHoldRuleModule().getWhetherHoldEarlyRepayMultiPeriod())) {
            boolean lastStagePayOff = context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF);
            return !lastStagePayOff && checkExistHoldPlan(context);
        }
        return false;
    }

    private boolean checkExistHoldPlan(StandIncomeNotifyContext context) {
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        return context.getStageIncomeBos().stream()
                .allMatch(v -> StandIncomeStageSceneType.ADVANCE.equals(v.getStageSceneType())
                        && !StagePlanStatusEnum.PAY_OFF.name().equals(stage2PlanMap.get(v.getStageNo()).getFundStatus()));
    }


    @Override
    public HbIncomeScenePreType scene() {
        return HbIncomeScenePreType.MULTI_REPAY_ADVANCE;
    }
}
