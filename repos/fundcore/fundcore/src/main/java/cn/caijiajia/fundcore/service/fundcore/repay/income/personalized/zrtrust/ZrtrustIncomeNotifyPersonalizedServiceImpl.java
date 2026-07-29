package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.zrtrust;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IFundStandardIncomeNotifyPersonalizedService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * @desc ：中融信托个性化，更新还款计划逻辑
 * @auth ：mickey
 * @date ：2023/2/13
 **/
@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ClearingRepayService clearingRepayService;

    @Override
    public Boolean noNeedIncome(IncomeNotify incomeNotify, StageOrder order) {
        return true;
    }

    @Override
    public void updateStagePlanFundStatus(IncomeNotify incomeNotify, StageOrder order) {
        if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans()))
            return;

        List<Integer> integers = incomeNotify.getNotifyPlans().stream()
                .filter(plan -> plan.getLeftAmount() == 0 && Objects.equals(plan.getStatus(), PAY_OFF.name()))
                .map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), integers);

        List<StagePlan> needUpdatePlan = stagePlans.stream().filter(localPlan -> !StagePlanStatusEnum.PAY_OFF.name().equals(localPlan.getFundStatus())).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(needUpdatePlan)) {
            List<Integer> transform = Lists.transform(needUpdatePlan, StagePlan::getStageNo);
            StagePlan updatePlan = new StagePlan();
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updatePlan.setFundRepaidTime(incomeNotify.getRepaymentDate());

            stagePlanService.updatePlanByOrderNoAndStageNoList(updatePlan, order.getStageOrderNo(), transform);

            if (order.getTotalStage().equals(Collections.max(integers))) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateOrder.setFundRepayTime(incomeNotify.getRepaymentDate());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
        clearingRepayService.changeFundStatusByIncome(needUpdatePlan, incomeNotify);
    }
}
