package cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.msfund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.channel.FundStandOutRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IFundStandardIncomeNotifyPersonalizedService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * 蒙商入账个性化操作
 */
@Slf4j
@Service
@SupportBank(BankEnum.MSFUND)
public class MsfundIncomeNotifyPersonalizedServiceImpl implements IFundStandardIncomeNotifyPersonalizedService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private FundStandOutRepayTrialService fundStandOutRepayTrialService;
//    @Override
//    public TransLog getFileRepayTransLog(IncomeNotify incomeNotify, StageOrder order) {
//        return fundStrandIncomeNotifyPushService.buildTransLog(incomeNotify, order, false, TransResultStatus.SUCCESS.name());
//    }

    @Override
    public String queryFundRepayInfo(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder stageOrder) {
        if (!Objects.equals(notifyPlan.getStatus(), PAY_OFF.name())) {
            return null;
        }
        log.info("MsfundIncomeNotifyPersonalizedServiceImpl_queryFundRepayInfo,{}", JSONObject.toJSONString(incomeNotify));
        if (stageOrder.getTotalStage().equals(notifyPlan.getStageNo())) {
            StagePlan stagePlan = stagePlanService.getStagePlanByStage(stageOrder.getStageOrderNo(), notifyPlan.getStageNo());
            //还款试算
            if (incomeNotify.getNotifyPlans().size() > 1 || DateUtils.compareDate(incomeNotify.getRepaymentDate(), stagePlan.getRepayDate()) < 0) {
                RepayTrialResp repayTrialResp = fundStandOutRepayTrialService.getRepayTrialInfo(incomeNotify.getStageOrderNo());
                return JSONObject.toJSONString(repayTrialResp);
            }
        }
        //还款计划
        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResultUnException(stageOrder);
//        List<RepayPlanStoreResult.RepayPlan> repayPlans = repayPlanStoreResult.getPlans();
//        RepayPlanStoreResult.RepayPlan repayPlan = repayPlans.stream().filter(o->o.getStageNo() == notifyPlan.getStageNo()).collect(Collectors.toList()).get(0);
        return JSONObject.toJSONString(repayPlanStoreResult);
    }
}
