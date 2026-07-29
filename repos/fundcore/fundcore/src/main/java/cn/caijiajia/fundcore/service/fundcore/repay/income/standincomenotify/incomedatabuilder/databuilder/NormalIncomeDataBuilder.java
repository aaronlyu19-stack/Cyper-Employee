package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：结清场景构建
 * @auth ：majc
 * @date ：2023/10/10
 **/
@Slf4j
@Component
public class NormalIncomeDataBuilder implements IncomeDataBuilder {

    /**
     * 默认为兜底场景
     * 正常入账的场景， 把当前剩余可入账分期，构建一个入账分期集
     * @param context
     * @param stageIncomePlanBos
     * @return
     */
    @Override
    public List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<Integer> incomeStage = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(incomeStage)) {
            context.getIncomeStageBatchList().add(Pair.of(incomeStage.stream().reduce(Integer::min).get(), incomeStage));
            return incomeStage;
        }
        return null;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        return CollectionUtils.isNotEmpty(stageIncomePlanBos) && stageIncomePlanBos.stream().anyMatch(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.NORMAL));
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.NORMAL;
    }
}
