package cn.caijiajia.repayengine.service.impl.event.compensate.handler;

import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.compensate.AbstractCompensateHandler;
import cn.caijiajia.repayengine.service.impl.event.compensate.CompensateHandlerEnum;
import cn.caijiajia.repayengine.service.impl.event.dto.StageOrderUnlockHandlerDto;
import cn.caijiajia.repayengine.service.impl.event.handler.CommonCompensateHandler;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/11/30
 */
@Component
public class StageOrderUnlockCompensateHandler extends AbstractCompensateHandler<StageOrderUnlockHandlerDto> {

    @Autowired
    private LoanCoreRepayService loanCoreRepayService;

    @Autowired
    private IEventService eventService;

    public void unlock(String lockSerial) {
        StageOrderUnlockHandlerDto dto = new StageOrderUnlockHandlerDto();
        dto.setBizSerial(lockSerial);
        commonHandle(dto);
    }

    @Override
    protected void saveEvent(StageOrderUnlockHandlerDto dto) {
        eventService.saveEvent(CommonCompensateHandler.buildEvent(CompensateHandlerEnum.STAGE_ORDER_UNLOCK, dto, dto.getBizSerial()), CommonConst.REPAY_ENGINE);
    }

    @Override
    public void simpleHandle(StageOrderUnlockHandlerDto stageOrderUnlockHandlerDto) {
        loanCoreRepayService.cancelRepayPlans(stageOrderUnlockHandlerDto.getBizSerial());
    }

    @Override
    protected CompensateHandlerEnum handlerEnum() {
        return CompensateHandlerEnum.STAGE_ORDER_UNLOCK;
    }
}
