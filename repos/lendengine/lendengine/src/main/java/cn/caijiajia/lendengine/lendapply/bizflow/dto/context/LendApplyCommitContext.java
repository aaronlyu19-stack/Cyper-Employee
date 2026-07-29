package cn.caijiajia.lendengine.lendapply.bizflow.dto.context;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 业务上下文不可存储用户敏感信息
 *
 * @author liMingLiang
 */
@Setter
@Getter
public class LendApplyCommitContext extends LendApplyContext {

    /**
     * 借款请求参数
     */
    @Valid
    @NotNull(message = "lendApplyCommitInput 不能为空")
    @FlowNodeBizData(type = ContextBizDataType.PROXY)
    private LendApplyCommitInput input;

    /**
     * 业务上下文，仅存储业务流程中lendengine产生的通用数据，不得存储大对象
     */
    @NotNull(message = "lendApplyBo 不能为空")
    private LendApplyBo lendApplyBo;

    /**
     * 流程数据传递
     */
    @NotNull(message = "flowTransfer 不能为空")
    private FlowTransfer flowTransfer;

}
