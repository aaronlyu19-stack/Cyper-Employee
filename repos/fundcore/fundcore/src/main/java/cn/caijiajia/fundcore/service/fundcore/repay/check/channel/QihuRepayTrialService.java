package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SupportBank(value = BankEnum.QHJT)
public class QihuRepayTrialService extends CommonRepayTrialService {
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private PsbcxjRepayTrialService repayTrialService;

    /**
     * 获取还款金额
     *
     * @param stageOrderNo
     * @return
     */
    @Override
    public Integer getRepayTrial(String stageOrderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        if (null == stageOrder) {
            return null;
        }
        return getTrialAmount(stageOrder);
    }

    @Override
    public Integer getRepayTrial(StageOrder stageOrder, List<RepayPlanStoreResult.RepayPlan> fundPlans) {
        return repayTrialService.getRepayTrial(stageOrder, fundPlans);
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.QHJT;
    }
}