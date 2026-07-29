package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limingliang
 */
@Data
public class GeneralStrategyBizFlowTime {

    /**
     * 决策流程发起时间
     */
    private LocalDateTime launchTime;

    /**
     * 决策执行前时间
     */
    private LocalDateTime strategyStartTime;

    /**
     * 决策执行后时间
     */
    private LocalDateTime strategyEndTime;

}
