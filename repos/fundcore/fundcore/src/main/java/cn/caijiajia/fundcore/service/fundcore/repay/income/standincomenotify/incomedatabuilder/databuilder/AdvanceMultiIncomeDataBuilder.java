package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @desc ：结清场景构建
 * @auth ：majc
 * @date ：2023/10/10
 **/
@Slf4j
@Component
public class AdvanceMultiIncomeDataBuilder implements IncomeDataBuilder {

    /**
     * 逾期宽限期内的结清场景
     * 业务场景：
     * a. 逾期多期，拆分单期推送（默认）
     * b. 合并推送
     *
     * @param context
     * @param stageIncomePlanBos
     * @return
     */
    @Override
    public List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<Integer> filterStages = new ArrayList<>();
        stageIncomePlanBos.stream().filter(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.ADVANCE)).forEach(v -> {
            context.getIncomeStageBatchList().add(Pair.of(v.getStageNo(), Arrays.asList(v.getStageNo())));
            filterStages.add(v.getStageNo());
        });
        return filterStages;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<String> checkItems = context.getCheckItems();
        return CollectionUtils.isNotEmpty(stageIncomePlanBos) && stageIncomePlanBos.stream().anyMatch(v ->
                v.getStageSceneType().equals(StandIncomeStageSceneType.ADVANCE)
                        && !StandIncomeChecker.checkBoolean(v.getHold())
                        && !checkItems.contains(RepayCheckEnum.REPAY_ADVANCE_MERGE.name())
                );
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.ADVANCE_MULTI;
    }
}
