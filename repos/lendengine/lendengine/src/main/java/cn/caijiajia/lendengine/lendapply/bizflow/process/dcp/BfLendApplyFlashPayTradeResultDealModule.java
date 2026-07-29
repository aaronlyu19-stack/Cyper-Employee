package cn.caijiajia.lendengine.lendapply.bizflow.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 与节点 {@link BfLendApplyFlashPayTradeResultCallbackModule} 必须拆为两个节点，保证交易结果一定持久化成功后，才可以告知上游处理成功
 *
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FLASH_PAY_TRADE_RESULT_DEAL)
public class BfLendApplyFlashPayTradeResultDealModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        LendApplyBo.FlashPay flashPay = lendApplyBo.fetchFlashPay();
        flashPay.setCallbackResolved(Boolean.TRUE);

        if (Boolean.TRUE.equals(Objects.requireNonNull(flashPay.getTradeSuccess()))) {
            lendApplyBo.updateLendResultReason("闪付回调交易成功");
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.FLASH_PAY_SUCCESS, Boolean.TRUE);
        } else {
            lendApplyBo.updateLendResultReason("闪付回调交易失败");
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.FLASH_PAY_SUCCESS, Boolean.FALSE);
        }
        return createSuccessProcessResult();
    }
}
