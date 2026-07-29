package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyContext;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author limingliang
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GeneralStrategyBizFlowContext extends LendApplyContext {

    /**
     * 业务流水号，与业务关联
     */
    private String bizSerial;

    /**
     * 时间相关
     */
    private GeneralStrategyBizFlowTime time;

    public GeneralStrategyBizFlowTime fetchTime() {
        if (time == null) {
            time = new GeneralStrategyBizFlowTime();
        }
        return time;
    }
}
