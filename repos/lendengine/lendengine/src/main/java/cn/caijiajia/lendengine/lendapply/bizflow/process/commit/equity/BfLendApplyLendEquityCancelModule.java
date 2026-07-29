package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 权益取消执行节点
 *
 * @author 付晓飞
 * @date 2025/6/7 10:38
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_CANCEL)
public class BfLendApplyLendEquityCancelModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private EquitySystemRpcService equitySystemRpcService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 判断当前订单是否需要创建权益，如果不需要直接返回
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        if (!equityInfo.isHasUsedEquity()) {
            return createSuccessProcessResult();
        }
        try {
            // 2. 需要取消，调用权益取消服务
            equitySystemRpcService.cancelEquityOrder(context.getInput().getUid(), lendApplyBo.getParentBizSerial());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("权益取消失败", lendApplyBo.getParentBizSerial()));
            return createPausedProcessResult("权益取消重试");
        }
        return createSuccessProcessResult();
    }

}
