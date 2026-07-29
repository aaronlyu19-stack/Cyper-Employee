package cn.caijiajia.fundcore.service.repay.compensatory;

import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CompensatoryHandlerFactory {

    @Autowired
    private List<AbstractCompensatoryHandler> compensatoryHandlers;

    @Autowired
    private CommonCompensatoryHandler commonCompensatoryHandler;

    public AbstractCompensatoryHandler findHandler(SendCompensatoryBo compensatoryBo) {
        for (AbstractCompensatoryHandler abstractCompensatoryHandler : compensatoryHandlers) {
            if (abstractCompensatoryHandler.ifSupport(compensatoryBo)) {
                return abstractCompensatoryHandler;
            }
        }
        return commonCompensatoryHandler;
    }
}
