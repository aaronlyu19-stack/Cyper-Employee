package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene;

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
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.enums.RepayCheckEnum.REPAY_ADVANCE_HOLD;
import static cn.caijiajia.insure.common.constant.StageOrderStatus.PAY_OFF;

@Slf4j
@Service
public class HbIncomeHoldAdvanceProcessor implements HbIncomeSceneProcessor {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    protected StageOrderService stageOrderService;

    /**
     * 处理器符合场景
     * 1. 非最后一期  && 需要提前还款hold
     * 2. 正常结清、本息结清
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
        // ========================== 1.更新分期 ==========================
        Set<Integer> advanceStageSet = context.getStageIncomeBos().stream().filter(v -> StandIncomeStageSceneType.ADVANCE.equals(v.getStageSceneType())).map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toSet());
        List<StagePlan> updatePlanList = new ArrayList<>();
        for (StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo : context.getStageIncomeBos()) {
            IncomeNotify.NotifyPlan notifyPlan = stageIncomePlanBo.getNotifyPlan();
            StagePlan stagePlan = stagePlanMap.get(notifyPlan.getStageNo());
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
            if (advanceStageSet.contains(notifyPlan.getStageNo())) {
                // 判断提前还款模式
                // 提前还当期需hold账
                RepayCheckEnum repayCheckEnum = context.getSceneType().contains(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF) ? RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE : RepayCheckEnum.REPAY_ADVANCE;
                updatePlan.setId(stagePlan.getId());
                updatePlan.setHbPreStatus(repayCheckEnum.name());
                updatePlanList.add(updatePlan);
                stageIncomePlanBo.setHold(true);
                // 如果不支持提前还，则推送日是本期的还款日
                stageIncomePlanBo.setDuePushDate(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYY_MM_DD));
            }
        }
        updatePlanList.stream().forEach(v -> stagePlanService.updateStagePlanSelective(v));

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

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        boolean repayAdvanceNeedHold;
        if (context.isFundConfigCheckFlag()) {
            // 提前还当期hold账
            String whetherHoldRepayAdvance = context.getFundConfigFundRepayRule().getFundIncomeHoldRuleModule().getWhetherHoldRepayAdvance();
            repayAdvanceNeedHold = HoldEnum.HOLD.name().equals(whetherHoldRepayAdvance);

        } else {
            List<String> checkItems = context.getCheckItems();
            repayAdvanceNeedHold = checkItems.contains(REPAY_ADVANCE_HOLD.name());
        }

        boolean lastStagePayOff = context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF);
        return repayAdvanceNeedHold
                && !lastStagePayOff
                && checkExistHoldPlan(context);
    }

    private boolean checkExistHoldPlan(StandIncomeNotifyContext context) {
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        return context.getStageIncomeBos().stream()
                .anyMatch(v -> StandIncomeStageSceneType.ADVANCE.equals(v.getStageSceneType())
                        && !StagePlanStatusEnum.PAY_OFF.name().equals(stage2PlanMap.get(v.getStageNo()).getFundStatus()));
    }



    @Override
    public HbIncomeScenePreType scene() {
        return HbIncomeScenePreType.REPAY_ADVANCE_HOLD;
    }
}
