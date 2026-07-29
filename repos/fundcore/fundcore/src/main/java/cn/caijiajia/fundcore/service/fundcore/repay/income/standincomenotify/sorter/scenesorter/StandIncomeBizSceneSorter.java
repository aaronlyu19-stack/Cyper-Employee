package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class StandIncomeBizSceneSorter {


    @Autowired
    private CommIncomePlanSceneChecker commIncomePlanSceneChecker;
    @Autowired
    private List<IncomePlanSceneChecker> incomePlanSceneCheckers;

    /**
     * 根据场景过滤处，不需要入账的分期
     * a. 业务场景 定义为不推送
     * b. 分期已结清不推送
     *
     * @param context
     * @return
     */
    public void process(StandIncomeNotifyContext context) {
        // 过滤 不符合入账的分期计划
        filterIncomeScenePlans(context);
    }

    /**
     * 过滤 不符合入账的分期计划
     * 不符合入账的场景：
     * 1.资方业务场景，不允许推送
     * a. 资方不允许推送
     * b. 该入账已推送
     * c. 资方强制推送
     * 2.资方该分期计划已推送
     *
     * @param context
     */
    private void filterIncomeScenePlans(StandIncomeNotifyContext context) {
        List<IncomePlanSceneChecker> checkers = incomePlanSceneCheckers.stream().filter(v -> v.support(context)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(checkers) && checkers.size() > 1) {
            log.warn("StandIncomeBizSceneSorter,超过1个以上的checker:{}", JSONObject.toJSONString(checkers));
            throw new RuntimeException("StandIncomeBizSceneSorter,超过1个以上的checker");
        }
        IncomePlanSceneChecker planSceneChecker = CollectionUtils.isNotEmpty(checkers) ? checkers.get(0) : commIncomePlanSceneChecker;
        Pair<Boolean,Boolean> checkOrder = planSceneChecker.checkAbleIncomeByOrder(context);
        List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomeBos = context.getStageIncomeBos();
        if (!checkOrder.getLeft()) {
            stageIncomeBos.stream().filter(v -> v.getAbleIncome() == null).forEach(v -> {
                v.setAbleIncome(false);
                v.setDebitRepay(checkOrder.getRight());
            });
            return;
        }
        stageIncomeBos.stream().forEach(v -> {
            Pair<Boolean, Boolean> income2Debit = planSceneChecker.checkAbleIncomeByPlan(v, context);
            if (income2Debit.getLeft()) {
                v.setAbleIncome(true);
            } else {
                v.setAbleIncome(false);
                v.setDebitRepay(income2Debit.getRight());
            }

        });

    }
}
