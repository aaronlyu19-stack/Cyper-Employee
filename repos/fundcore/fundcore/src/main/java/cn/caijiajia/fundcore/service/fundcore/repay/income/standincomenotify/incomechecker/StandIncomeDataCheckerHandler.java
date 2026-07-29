package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomechecker;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @desc ：标准入账数据验证器
 * @auth ：majc
 * @date ：2023/9/21
 **/
@Slf4j
@Component
public class StandIncomeDataCheckerHandler implements BaseStandIncomeNotifyHandler {

    /**
     * 推送标记场景：(默认 FALSE)
     * 提前还款 hold 账的，不推送（FALSE）
     *
     * @param context
     * @param oriReq
     * @return
     */
    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }


    /**
     * 标准入账-入账数据检查
     * a. 检查数据是否存在， 无，则流程终结
     * b. 检查是否符合DEBT_REPAY
     * c. 检查没有HOLD账，也不需要入账的分期，无，则流程终结
     */
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        if (CollectionUtils.isEmpty(context.getStageIncomeBos())) {
            context.setHandlerExit(Pair.of(handlerType(), true));
            return;
        }

        List<StandIncomeNotifyContext.StageIncomePlanBo> debtPlanBoList = context.debtPlanList();
        List<StandIncomeNotifyContext.StageIncomePlanBo> incomePlanBoList = context.incomePlanList();
        List<String> checkItems = context.getCheckItems();
        boolean present = CollectionUtils.isNotEmpty(debtPlanBoList);

        // 资方代偿后是否需要推送真实还款数据
        if (present && context.isFundConfigCheckFlag() && PushRuleEnum.PUSH.name().equals(context.getFundConfigFundRepayRule().getFundIncomePushRuleModule().getPushActualRepayAfterCompensation())) {
            return;
        }
        if (checkItems.contains(RepayCheckEnum.DEBT_REPAY.name()) && present) {
            return;
        }
        present = incomePlanBoList.stream().filter(v -> !Boolean.TRUE.equals(v.getHold())).findFirst().isPresent();
        if (!present) {
            context.setHandlerExit(Pair.of(handlerType(), true));
            return;
        }
    }


    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.DATA_CHECK;
    }
}
