package cn.caijiajia.repayengine.service.impl.event.compensate;

import cn.caijiajia.repayengine.service.impl.event.dto.StageOrderUnlockHandlerDto;
import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/11/30
 */
public enum CompensateHandlerEnum {

    /**
     * CompensateHandlerEnum
     */
    STAGE_ORDER_UNLOCK("客户账订单解锁", StageOrderUnlockHandlerDto.class),
    ;

    @Getter
    private final String caption;

    @Getter
    private final Class<?> clz;

    CompensateHandlerEnum(String caption, Class<?> clz) {
        this.caption = caption;
        this.clz = clz;
    }
}
