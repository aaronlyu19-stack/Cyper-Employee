package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author limingliang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeneralStrategyReq<T> {

    /**
     * 通用策略业务流水号，与业务关联
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * bizFlow流水号，保证唯一
     */
    @NotBlank(message = "bizFlowBizSerial 不能为空")
    private String bizFlowBizSerial;

    /**
     * 通用决策枚举
     */
    @NotNull(message = "bizDecisionGeneralEnum 不能为空")
    private BizDecisionGeneralEnum bizDecisionGeneralEnum;

    /**
     * 策略输入项构建业务上下文
     */
    @NotNull(message = "bizContext 不能为空")
    private T bizContext;

    /**
     * 策略输入项列表
     */
    private List<IElementProvided> elementReqList;

    /**
     * 策略响应参数列表
     */
    @NotEmpty(message = "elementRespList 不能为空")
    private List<IElementProvided> elementRespList;

}
