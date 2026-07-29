package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 国民个性化，更新还款计划逻辑
 * <p>
 * Created by huangshimin on 2022-08-26.
 */
@Service
@SupportBank(value = BankEnum.GMTRUST, supportBanks = {BankEnum.XZTRUSTV2,BankEnum.ZCTRUST,BankEnum.GUOMINTRUST})
public class GmtrustIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private ClearingRepayService clearingRepayService;

    @Override
    public Boolean noNeedIncome(IncomeNotify incomeNotify, StageOrder order) {
        return true;
    }

    @Override
    public void updateStagePlanFundStatus(IncomeNotify incomeNotify, StageOrder order) {
        if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
            return;
        }

        // 资方
        List<Integer> integers = incomeNotify.getNotifyPlans().stream()
                .filter(notifyPlan ->
                        notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                                || notifyPlan.getFeeFree() > 0))
                .map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(integers)) {
            return;
        }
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

            // 修改对资状态为结清
            clearingRepayService.changeFundStatusByIncome(needUpdatePlan, incomeNotify);
        } else {
            stagePlans.forEach(plan -> {
                if (plan.getFundRepaidTime() != null && DateUtils.compareDate(plan.getFundRepaidTime(), incomeNotify.getRepaymentDate()) != 0) {
                    RepayDetailLogWithBLOBs repayDetailLog = new RepayDetailLogWithBLOBs();
                    repayDetailLog.setCreatedAt(plan.getFundRepaidTime());
                    repayDetailLogService.updateDetailLogByBizSerialAndStageNo(repayDetailLog, incomeNotify.getBizSerial(), plan.getStageNo());
                }
            });
        }

    }
}
