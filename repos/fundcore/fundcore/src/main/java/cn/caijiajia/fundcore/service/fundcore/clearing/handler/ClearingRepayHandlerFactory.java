package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClearingRepayHandlerFactory {

    @Autowired
    private List<AbstractClearingRepayHandler> repayHandlerList;

    public AbstractClearingRepayHandler findHandler(ClearingBizType bizType) {
        for (AbstractClearingRepayHandler abstractClearingRepayHandler : repayHandlerList) {
            if(abstractClearingRepayHandler.bizType().equals(bizType.name())) {
                return abstractClearingRepayHandler;
            }
        }
        return null;
    }
}
