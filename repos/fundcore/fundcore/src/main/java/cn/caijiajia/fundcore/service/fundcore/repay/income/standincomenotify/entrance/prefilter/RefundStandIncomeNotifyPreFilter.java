package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.entrance.prefilter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * 小贷退货，可能存在先发生部分退货，然后客户再结清，这个时候推送过来的是缩期后的还款计划，需要把后面hb已结清的分期，也添加进去
 *
 * @author 黄士民
 * @date 2024/12/10 17:12
 */
@Service
public class RefundStandIncomeNotifyPreFilter implements StandIncomeNotifyPreFilter {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    protected StagePlanService stagePlanService;

    @Autowired
    private DefaultStandIncomeNotifyPreFilter defaultStandIncomeNotifyPreFilter;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    @Override
    public List<StandIncomeNotifyContext.StageIncomePlanBo> filter(StandIncomeNotifyContext context) {
        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos = defaultStandIncomeNotifyPreFilter.filter(context);

        IncomeNotify incomeNotify = context.getIncomeNotify();

        StageOrder order = context.getStageOrder();
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(order.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());

        // 如果不是全部结清，不需要添加已结清的分期
        if (!incomeNotify.getNotifyPlans().stream().allMatch(plan -> StagePlanStatusEnum.PAY_OFF.name().equals(plan.getStatus()))) {
            return stageIncomePlanBos;
        }

        List<Integer> integers = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        // 如果不再本次incomeNotify里的分期，都是payoff则可以填充进上下文
        if (!fundLendingPlan.stream().filter(p -> !integers.contains(p.getStageNo())).allMatch(p -> StagePlanStatusEnum.PAY_OFF.name().equals(p.getHbStatus()))) {
            return stageIncomePlanBos;
        }

        List<Integer> incomeStage = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
        List<StagePlan> advancePlans = fundLendingPlan.stream()
                .filter(v -> !incomeStage.contains(v.getStageNo()))
                .collect(Collectors.toList());

        // 将所有的待还的分期的入账记录查出来，重新填充plan
        List<Integer> advanceStages = Lists.transform(advancePlans, StagePlan::getStageNo);
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(incomeNotify.getStageOrderNo(), advanceStages);
        Map<Integer, List<RepayDetailLog>> repayLogsMap = repayDetailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));
        for (Map.Entry<Integer, List<RepayDetailLog>> integerListEntry : repayLogsMap.entrySet()) {
            Integer stageNo = integerListEntry.getKey();
            List<RepayDetailLog> repayDetailLogs = integerListEntry.getValue();
            IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
            notifyPlan.setStatus(PAY_OFF.name());
            notifyPlan.setLeftAmount(0);
            notifyPlan.setStageNo(stageNo);
            notifyPlan.setStageOrderNo(incomeNotify.getStageOrderNo());
            fundStrandIncomeNotifyPusher.fillNotifyPlan(notifyPlan, repayDetailLogs);
            incomeNotify.getNotifyPlans().add(notifyPlan);
        }

        incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));

        return defaultStandIncomeNotifyPreFilter.filter(context);
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        List<TransLog> transLogs = transLogService.selectTransLogListByOrderNoAndTransType(context.getIncomeNotify().getStageOrderNo(), TransType.REFUND.name());
        return CollectionUtils.isNotEmpty(transLogs);
    }

    @Override
    public PreFilterScene scene() {
        return PreFilterScene.REFUND_ORDER;
    }
}
