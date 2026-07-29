package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder.IncomeDataBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class StandIncomeDataBuilderHandler implements BaseStandIncomeNotifyHandler {


    @Autowired
    private List<IncomeDataBuilder> incomeDataBuilderList;


    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    @Override
    public boolean preCheck(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        List<StandIncomeNotifyContext.StageIncomePlanBo> incomePlanList = context.incomePlanList();
        List<StandIncomeNotifyContext.StageIncomePlanBo> filterIncomePlanBos = incomePlanList.stream()
                .filter(v -> !Boolean.TRUE.equals(v.getHold())).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(filterIncomePlanBos);
    }

    /**
     * 根据各个场景进行对应的入账数据组装
     * a. 正常还款
     * b. 提前结清
     * c. 逾期还款
     *
     * @param context
     * @param oriReq
     */
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        List<StandIncomeNotifyContext.StageIncomePlanBo> incomePlanList = context.incomePlanList();
        List<StandIncomeNotifyContext.StageIncomePlanBo> filterIncomePlanBos = incomePlanList.stream()
                .filter(v -> !Boolean.TRUE.equals(v.getHold())).collect(Collectors.toList());

        List<Integer> flagStageList = new ArrayList<>();
        /**
         * 场景根据对应的序号，升序校验是否支持
         * 获取到支持的构造器，构造对应场景符合的可用分期计划
         * 一旦一个构造器命中一个分期，后续分期不会再处理
         */
        incomeDataBuilderList.stream().sorted(Comparator.comparingInt(v -> v.scene().getSort())).forEach(v -> {
            if (!v.support(context, filterIncomePlanBos)) {
                return;
            }
            List<StandIncomeNotifyContext.StageIncomePlanBo> incomePlanBos = filterIncomePlanBos.stream().filter(j -> !flagStageList.contains(j.getStageNo())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(incomePlanBos)) {
                return;
            }
            List<Integer> filterStage = v.hand(context, incomePlanBos);
            Optional.ofNullable(filterStage).ifPresent(a -> flagStageList.addAll(a));
        });

    }

    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.INCOME_DATA_BUILDER;
    }
}
