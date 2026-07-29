package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto;

import lombok.*;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author limingliang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeneralStrategyResp {

    /**
     * 指定参数响应
     */
    @NotNull(message = "paramRespMap 不能为空")
    private Map<String, Object> paramRespMap;

    @NotNull(message = "time 不能为空")
    private Time time;

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class Time extends GeneralStrategyBizFlowTime {

        /**
         * 决策流程结束时间
         */
        private LocalDateTime finishTime;
    }

}
