package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomehand;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeHandlerType;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.BaseStandIncomeNotifyHandler;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomehand.processor.IncomePushProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Slf4j
@Component
public class StandIncomePushHandlerHandler implements BaseStandIncomeNotifyHandler {

    @Autowired
    private List<IncomePushProcessor> incomePushProcessors;

    @Override
    public boolean support(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        return false;
    }

    /**
     * 标准入账-入账执行
     * a.根据上游组装的数据，开始执行推送
     *  1. 正常入账
     *  2. 债转推送
     */
    @Override
    public void execute(StandIncomeNotifyContext context, IncomeNotify oriReq) {
        incomePushProcessors.stream().sorted(Comparator.comparingInt(v -> v.processorType().getSort())).forEach(v -> {
            boolean support = v.support(context);
            if (support) {
                v.hand(context);
            }
        });

    }

    @Override
    public boolean ifBase() {
        return true;
    }

    @Override
    public StandIncomeHandlerType handlerType() {
        return StandIncomeHandlerType.INCOME_HAND;
    }

}
