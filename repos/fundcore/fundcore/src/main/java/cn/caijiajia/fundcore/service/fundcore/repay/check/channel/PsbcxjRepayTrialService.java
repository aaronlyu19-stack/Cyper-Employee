package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@SupportBank(value = BankEnum.PSBCXJ)
@Service
public class PsbcxjRepayTrialService extends CommonRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    /**
     * 获取中邮消金提前结清金额
     * @param stageOrderNo 订单号
     * @return 返回提前结清金额
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        return getTrialAmount(stageOrder);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.PSBCXJ;
    }

    @Override
    public Integer getRepayTrial(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        if (CollectionUtils.isNotEmpty(fundPlans)) {
            List<RepayPlanStoreResult.RepayPlan> collect = fundPlans.stream().filter(fundPlan -> BankPlanStatusEnum.PAY_OFF != fundPlan.getCurrentStatus())
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(collect)) {
                long count = collect.stream().filter(fundPlan -> BankPlanStatusEnum.OVERDUE == fundPlan.getCurrentStatus()).count();
                if (count > 0) {
                    return collect.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getRemainAmount).sum();
                } else {
                    return getTrialAmount(stageOrder);
                }
            }
        }
        return 0;
    }
}
