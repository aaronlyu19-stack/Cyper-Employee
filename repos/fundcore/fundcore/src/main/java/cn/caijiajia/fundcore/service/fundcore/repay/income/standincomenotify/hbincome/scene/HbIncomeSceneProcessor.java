package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.hbincome.scene;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public interface HbIncomeSceneProcessor {

    void hand(StandIncomeNotifyContext context);

    boolean support(StandIncomeNotifyContext context);

    HbIncomeScenePreType scene();

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static enum HbIncomeScenePreType {
        MULTI_REPAY_ADVANCE(7, "提前还多期逻辑"),
        SUPPORT_REPAY_ADVANCE(9, "支持提前还款"),
        REPAY_ADVANCE_HOLD(10, "提前还款hold账"),
        DEFAULT(99, "正常还款"),
        ;
        private int sort;
        private String msg;
    }
}
