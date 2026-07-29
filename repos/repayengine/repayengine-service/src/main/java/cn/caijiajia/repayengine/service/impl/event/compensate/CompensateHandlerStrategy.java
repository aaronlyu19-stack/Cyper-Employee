package cn.caijiajia.repayengine.service.impl.event.compensate;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.service.impl.event.compensate.handler.StageOrderUnlockCompensateHandler;
import cn.caijiajia.repayengine.service.impl.event.dto.StageOrderUnlockHandlerDto;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/11/30
 */
@Service
public class CompensateHandlerStrategy {

    @Autowired
    private StageOrderUnlockCompensateHandler stageOrderUnlockCompensateHandler;

    public void handle(CompensateHandlerEnum handlerEnum, Object obj) {
        switch (handlerEnum) {
            case STAGE_ORDER_UNLOCK:
                stageOrderUnlockCompensateHandler.simpleHandle((StageOrderUnlockHandlerDto) obj);
                break;
            default:
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.COMPENSATE_HANDLER_NOT_FOUND, handlerEnum.name());
        }
    }
}
