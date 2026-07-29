package cn.caijiajia.fundcore.service.reconv2.repushrepaynotify;

import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RePushRepayNotifyFactory {
    @Autowired
    private List<IRePushRepayNotifyHandler> rePushRepayNotifyHandlers;
    @Autowired
    private BaseRePushRepayNotifyHandler baseRePushRepayNotifyHandler;

    public IRePushRepayNotifyHandler findHandler(FundCoreRepayReconContext context) {
        return rePushRepayNotifyHandlers.stream()
                .sorted(Comparator.comparingInt(IRePushRepayNotifyHandler::orderBy))
                .filter(handler -> handler.support(context))
                .findFirst()
                .orElse(baseRePushRepayNotifyHandler);
    }
}
