package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank.fundtag;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;

/**
 * 调用资方打标策略参数组装
 *
 * @author 付晓飞
 * @date 2023/6/27 6:09 下午
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_SELECT_BANK_FUND_TAG_PREVIOUS)
public class BfLendApplySelectBankFundTagPreviousModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_DO_FLASH_PAY_MARK_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        processContext.getFacts().put(BizFlowConstants.FACTS_BUSINESS_MODEL, context.getLendApplyBo().getCutLineMode());
        processContext.getFacts().put(BizFlowConstants.FACTS_UID, context.getInput().getUid());
        processContext.getFacts().put(BizFlowConstants.FACTS_LEND_ROUTE_PROCESS_HIT_LIST, Arrays.asList(context.getLendApplyBo().fetchLendRecordDataBo().getAssetId()));

        return createSuccessProcessResult();
    }
}
