package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.FlowTransfer;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.LoanCoreStageOrderConfirmService;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import cn.caijiajia.lendengine.service.loan.OrderInfoLCBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplyStageOrderConfirmBaseModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LoanCoreStageOrderConfirmService loanCoreStageOrderConfirmService;

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private Configs configs;

    /**
     * 构建入账请求入参
     */
    protected abstract NewConfirmOrderReq buildNewConfirmOrderReq(LendApplyCommitInput input, LendApplyBo lendApplyBo);

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        NewConfirmOrderReq newCreateOrderReq = buildNewConfirmOrderReq(input, lendApplyBo);
        doConfirm(context, newCreateOrderReq);
        return createSuccessProcessResult();
    }

    private void doConfirm(LendApplyCommitContext context, NewConfirmOrderReq newCreateOrderReq) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        OrderInfoLCBo orderInfoLcBo = loanCoreService.queryLoanOrderV2(newCreateOrderReq);
        orderInfoLcBo.setBank(newCreateOrderReq.getBank());
        orderInfoLcBo.setAssetId(newCreateOrderReq.getAssetId());

        loanCoreStageOrderConfirmService.lendTrailNewV2AndDoConfirm(newCreateOrderReq, orderInfoLcBo, input, lendApplyBo);

        if (configs.getFocusLoanZhxAssetIdList().contains(lendRecordDataBo.getAssetId())) {
            FlowTransfer flowTransfer = BizFlowFieldGetter.flowTransfer(context);
            flowTransfer.setOrderInfoLcBo(orderInfoLcBo);
            flowTransfer.setNewCreateOrderReq(newCreateOrderReq);
        }
    }
}
