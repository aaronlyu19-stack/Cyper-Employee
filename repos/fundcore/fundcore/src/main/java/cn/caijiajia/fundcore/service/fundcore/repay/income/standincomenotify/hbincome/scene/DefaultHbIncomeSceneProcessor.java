package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

@Slf4j
@Component
public class DefaultHbIncomeSceneProcessor implements HbIncomeSceneProcessor {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    protected ClearingRepayService clearingRepayService;

    /**
     * a.正常分期结清
     * b.订单结清
     * c.最后一期结清也会算在内
     *
     * @param context
     */
    @Override
    public void hand(StandIncomeNotifyContext context) {
        IncomeNotify incomeNotify = context.getIncomeNotify();

        StageOrder order = context.getStageOrder();

        if (CollectionUtils.isEmpty(context.getStageIncomeBos())) {
            return;
        }
        Map<Integer, StagePlan> stagePlanMap = context.getStage2PlanMap();


        // ========================== 1.更新分期 ==========================
        List<StagePlan> updatePlanList = new ArrayList<>();
        for (StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo : context.getStageIncomeBos()) {
            IncomeNotify.NotifyPlan notifyPlan = stageIncomePlanBo.getNotifyPlan();
            // 入账对应数据库中的stagePlan
            StagePlan stagePlan = stagePlanMap.get(notifyPlan.getStageNo());

            if (Objects.isNull(stagePlan) || Objects.equals(stagePlan.getHbStatus(), PAY_OFF.name()) || !stageIncomePlanBo.getIncomeSceneType().equals(StandIncomeSceneType.NORMAL_PAY_OFF)) {
                continue;
            }
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(stagePlan.getId());
            updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
            updatePlan.setStageNo(stagePlan.getStageNo());
            updatePlanList.add(updatePlan);
            // 同步变更上线文内容
            stagePlan.setHbStatus(updatePlan.getHbStatus());
            stagePlan.setHbRepaidTime(updatePlan.getHbRepaidTime());
        }
        updatePlanList.stream().forEach(v -> stagePlanService.updateStagePlanSelective(v));

        // ========================== 2.更新订单 ==========================
        List<Integer> updateStageList = updatePlanList.stream().map(StagePlan::getStageNo).collect(Collectors.toList());

        if (!Objects.equals(order.getHbStatus(), PAY_OFF.name())) {
            if (CollectionUtils.isEmpty(updateStageList)) {
                return;
            }
            if (!stagePlanService.isStagePlanHbPayOff(order.getStageOrderNo())) {
                return;
            }
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            StagePlan updatePlan = new StagePlan();
            updatePlan.setIsSettleUpStart("settle start");
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, order.getStageOrderNo(), updateStageList.stream().reduce(Math::min).orElse(0));

            Optional.ofNullable(updateOrder.getHbStatus()).ifPresent(v -> order.setHbStatus(v));
            Optional.ofNullable(updateOrder.getSettleUpAt()).ifPresent(v -> order.setSettleUpAt(v));
        }

    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        return false;
    }

    @Override
    public HbIncomeScenePreType scene() {
        return HbIncomeScenePreType.DEFAULT;
    }
}
