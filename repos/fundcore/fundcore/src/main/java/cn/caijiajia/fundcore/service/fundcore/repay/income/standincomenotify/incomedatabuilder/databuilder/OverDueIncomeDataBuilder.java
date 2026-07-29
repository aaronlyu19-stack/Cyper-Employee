package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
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
public class OverDueIncomeDataBuilder implements IncomeDataBuilder {

    /**
     * 逾期宽限期内的结清场景
     * 业务场景：
     *  a. 逾期多期，拆分单期推送（默认）
     *  b. 合并推送
     * @param context
     * @param stageIncomePlanBos
     * @return
     */
    @Override
    public List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<String> checkItems = context.getCheckItems();
        List<Integer> filterStages = new ArrayList<>();
        boolean overdueMultiPeriodPushLogic;
        if (context.isFundConfigCheckFlag()) {
            overdueMultiPeriodPushLogic = PushRuleEnum.PUSH_IN_ONE.name().equals(context.getFundConfigFundRepayRule().getFundIncomeOverdueMultiPushModule().getOverdueMultiPeriodPushLogic());
        } else {
            overdueMultiPeriodPushLogic = checkItems.contains(RepayCheckEnum.BEFORE_DEBT_MULTI_OVERDUE_MERGE_REPAY.name());
        }
        if (!overdueMultiPeriodPushLogic) {
            stageIncomePlanBos.stream().filter(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN)).forEach(v -> {
                context.getIncomeStageBatchList().add(Pair.of(v.getStageNo(), Arrays.asList(v.getStageNo())));
                filterStages.add(v.getStageNo());
            });
        }
        return filterStages;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        if (CollectionUtils.isNotEmpty(stageIncomePlanBos)) {
            if (context.isFundConfigCheckFlag()) {
                return stageIncomePlanBos.stream().allMatch(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN));
            }
            return stageIncomePlanBos.stream().anyMatch(v -> v.getStageSceneType().equals(StandIncomeStageSceneType.OVER_DUE_IN));
        }

        return false;
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.OVER_DUE_IN;
    }
}
