package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.constant.HoldEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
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
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.insure.common.constant.StageOrderStatus.PAY_OFF;

@Slf4j
@Service
public class HbIncomeAdvanceProcessor implements HbIncomeSceneProcessor {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StandIncomeChecker standIncomeChecker;

    /**
     * 处理器符合场景
     * 可能出现的分期：提前还当期，跨期提前还
     * 处理的场景： 跨期hold，多期还
     * 循序所有提前还款分期
     * 1.不hold
     * 2.hold
     * 打标，设置推送日期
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

            // 应推送日期为：上一期还款日的第二天
            if (!Objects.equals(1, stagePlan.getStageNo())
                    && standIncomeChecker.checkInterTemporalRepayAdvance(stagePlan, integerStagePlanMap.get(stagePlan.getStageNo() - 1))) {
                RepayCheckEnum repayCheckEnum = context.getSceneType().contains(StandIncomeSceneType.PRINCIPAL_INTEREST_PAY_OFF) ? RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE : RepayCheckEnum.REPAY_ADVANCE;
                String duePushDate = DateUtils.dateToString(DateUtils.addDay(integerStagePlanMap.get(stagePlan.getStageNo() - 1).getRepayDate(), 1), DateStyle.YYYY_MM_DD);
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
     * 1. 不支持HOLD
     * 2. 支持提前还当期
     * 3. 分期存在提前还
     * 4. 订单非结清
     * 5. 在灰度开关内
     *
     * @param context
     * @return
     */
    @Override
    public boolean support(StandIncomeNotifyContext context) {
        boolean lastStagePayOff = context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF);
        boolean repayAdvanceNeedHold;
        if (context.isFundConfigCheckFlag()) {
            // 提前还当期不需要hold账
            String whetherHoldRepayAdvance = context.getFundConfigFundRepayRule().getFundIncomeHoldRuleModule().getWhetherHoldRepayAdvance();
            repayAdvanceNeedHold = HoldEnum.UN_HOLD.name().equals(whetherHoldRepayAdvance);
        } else {
            repayAdvanceNeedHold = BooleanUtils.isFalse(context.getRepayConfig().getRepayCheckModule().getWhetherHoldAccount())
                    && repayConfigs.getGrayIncomeNotifyBanks().get(RepayCheckEnum.REPAY_ADVANCE.toString()).contains(context.getBank());
        }
        return repayAdvanceNeedHold && !lastStagePayOff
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
        return HbIncomeScenePreType.SUPPORT_REPAY_ADVANCE;
    }
}
