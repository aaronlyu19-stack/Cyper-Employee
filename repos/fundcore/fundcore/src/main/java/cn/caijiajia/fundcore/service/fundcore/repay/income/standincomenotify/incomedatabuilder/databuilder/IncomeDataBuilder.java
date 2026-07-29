package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

public interface IncomeDataBuilder {

    List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos);


    boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos);

    StandIncomeDataBuilderType scene();


    @Getter
    @AllArgsConstructor
    public static enum Weight {
        H(1, "高"),
        M(2, "中"),
        L(3, "低"),
        B(99, "基础"),
        ;
        private int sort;
        private String msg;
    }
}
