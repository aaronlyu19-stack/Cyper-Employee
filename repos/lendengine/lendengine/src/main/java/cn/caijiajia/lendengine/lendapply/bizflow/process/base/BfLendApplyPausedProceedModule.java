package cn.caijiajia.lendengine.lendapply.bizflow.process.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;

/**
 * 首次暂停节点
 *
 * @author fuxiaofei
 * at 2022/8/2 2:34 下午
 */
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_PAUSED)
public class BfLendApplyPausedProceedModule extends AbstractLendApplyCommitBizFlowService {
    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        if (!BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY).orElse(Boolean.FALSE)) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.TRUE);
            return createPausedProcessResult("暂停节点-首次进入暂停");
        }
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
        return createSuccessProcessResult();
    }
}
