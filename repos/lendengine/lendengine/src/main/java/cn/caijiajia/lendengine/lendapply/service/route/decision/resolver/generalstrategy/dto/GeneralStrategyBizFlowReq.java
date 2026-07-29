package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author limingliang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeneralStrategyBizFlowReq<T> {

    /**
     * bizFlow流水号，可能与业务无关
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * bizFlow 通用上下文
     */
    @NotNull(message = "bizFlowContext 不能为空")
    private GeneralStrategyBizFlowContext bizFlowContext;

    @NotNull(message = "facts 不能为空")
    private Map<String, Object> facts;

    @NotNull(message = "generalStrategyReq 不能为空")
    private GeneralStrategyReq<T> generalStrategyReq;

}
