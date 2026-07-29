package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomehand.processor;

import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

public interface IncomePushProcessor {

    void hand(StandIncomeNotifyContext context);

    boolean support(StandIncomeNotifyContext context);

    ProcessorType processorType();

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static enum ProcessorType {
        DEBIT(10, "债转"),
        INCOME(20, "入账"),
        ;
        private int sort;
        private String msg;
    }
}
