package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomehand.processor;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Component
public class DebtIncomePushProcessor implements IncomePushProcessor {
    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;


    /**
     * 债转推送
     * 所有不符合入账的场景，都会走该处理器
     * 目前不符合入账流程且需要债转推送的分期计划场景
     * 1. 资方已结清
     * 2. 资方逾期宽限期外
     *
     * @param context
     */
    @Override
    public void hand(StandIncomeNotifyContext context) {
        StageOrder order = context.getStageOrder();
        IncomeNotify incomeNotify = context.getIncomeNotify();
        List<String> checkItems = context.getCheckItems();
        AtomicInteger seqNo = new AtomicInteger(0);
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        List<StagePlan> debtRepayPlan = context.debtPlanList().stream().map(v -> stage2PlanMap.get(v.getStageNo())).collect(toList());
        Map<Integer, IncomeNotify.NotifyPlan> integerNotifyPlanMap = incomeNotify.getNotifyPlans().stream().collect(toMap(IncomeNotify.NotifyPlan::getStageNo, Function.identity()));
        // 判断是债转后逾期多期还款，是否需要拆分推送资方
        if (!checkItems.contains(RepayCheckEnum.DEBT_REPAY_MERGE_REPAY.name())) {
            debtRepayPlan.stream().sorted(Comparator.comparingInt(StagePlan::getStageNo)).forEach(v -> {
                IncomeNotify.NotifyPlan notifyPlan = integerNotifyPlanMap.get(v.getStageNo());
                IncomeNotify notify = copyIncomeNotify(incomeNotify, v.getStageNo().equals(v.getTotalStage()));
                notify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
                notify.setNotifyPlans(Lists.newArrayList(notifyPlan));
                fundStrandIncomeNotifyPusher.pushIncomeNotify(notify, true);
            });
        } else {
            List<Integer> integerList = debtRepayPlan.stream().map(StagePlan::getStageNo).collect(toList());
            IncomeNotify dueSettleNotify = copyIncomeNotify(incomeNotify, Collections.max(integerList).equals(order.getTotalStage()));
            dueSettleNotify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
            List<IncomeNotify.NotifyPlan> plans = new ArrayList<>();
            integerList.forEach(i -> plans.add(integerNotifyPlanMap.get(i)));
            dueSettleNotify.setNotifyPlans(plans);
            fundStrandIncomeNotifyPusher.pushIncomeNotify(dueSettleNotify, true);
            incomeNotify.getNotifyPlans().removeIf(plan -> integerList.contains(plan.getStageNo()));
        }
    }

    /**
     * 这边copy一个incomeNotify
     *
     * @param incomeNotify
     * @param isSettle
     * @return
     */
    private IncomeNotify copyIncomeNotify(IncomeNotify incomeNotify, boolean isSettle) {
        IncomeNotify dueSettleNotify = new IncomeNotify();
        BeanUtils.copyProperties(incomeNotify, dueSettleNotify);
        // 因为分开推送，首期不能是判断是结清。
        Optional.ofNullable(incomeNotify.getExt()).ifPresent(ext -> {
            JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
            jsonObject.put("settle", isSettle);
            dueSettleNotify.setExt(JSONObject.toJSONString(jsonObject));
        });
        return dueSettleNotify;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        if (context.isFundConfigCheckFlag()) {
            FundConfigFundRepayRule fundConfigFundRepayRule = context.getFundConfigFundRepayRule();
            return PushRuleEnum.PUSH.name().equals(fundConfigFundRepayRule.getFundIncomePushRuleModule().getPushActualRepayAfterCompensation());
        }
        return CollectionUtils.isNotEmpty(context.debtPlanList()) && context.getCheckItems().contains(RepayCheckEnum.DEBT_REPAY.name());
    }


    @Override
    public ProcessorType processorType() {
        return ProcessorType.DEBIT;
    }
}
