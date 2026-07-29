package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 上海信托不支持提前还当期
 *
 * Created by huangshimin on 2022-05-11.
 */
@Service
@SupportBank(BankEnum.SHTRUST)
public class ShtrustIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean isPersonalizedHold(IncomeNotify incomeNotify, List<StagePlan> plans ,List<String> checkItems) {
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);
        if (stagePlans.size() == 1 && stagePlanService.isRepayAdvance(stagePlans.get(0), stagePlans.get(0).getFund())) {
            // 最后一期提前还款当做结清
            return !islastStage(stagePlans);
        }
        return false;
    }


    public boolean islastStage(List<StagePlan> stagePlans) {
        if (stagePlans.size() == 1) {
            StagePlan stagePlan = stagePlans.get(0);
            return stagePlan.getStageNo().intValue() == stagePlan.getTotalStage();
        } else {
            return false;
        }
    }
}
