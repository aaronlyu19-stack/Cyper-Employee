package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.stageorderconfirm;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.FlowTransfer;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.focusloancore.FocusLoanCoreService;
import cn.caijiajia.lendengine.service.loan.NewConfirmOrderReq;
import cn.caijiajia.lendengine.service.loan.OrderInfoLCBo;
import cn.sunline.gateway.common.bo.BankStageOrderBo;
import cn.sunline.gateway.common.req.GetStageOrderReq;
import cn.sunline.gateway.proxy.FocusLoanCoreGatewayProxyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FOCUS_LOAN_ZHX_CONFIRM)
public class BfLendApplyFocusLoanZhxConfirmModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FocusLoanCoreGatewayProxyService focusLoanCoreGatewayProxyService;

    @Autowired
    private FocusLoanCoreService focusLoanCoreService;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        FlowTransfer flowTransfer = BizFlowFieldGetter.flowTransfer(context);
        OrderInfoLCBo orderInfoLcBo = flowTransfer.getOrderInfoLcBo();
        NewConfirmOrderReq newCreateOrderReq = flowTransfer.getNewCreateOrderReq();

        if (configs.getFocusLoanZhxAssetIdList().contains(lendRecordDataBo.getAssetId())) {
            GetStageOrderReq getStageOrderReq = new GetStageOrderReq();
            getStageOrderReq.setOrderNo(lendApplyBo.getStageOrderNo());
            BankStageOrderBo bankStageOrderBo = focusLoanCoreGatewayProxyService.getStageOrder(getStageOrderReq);
            //跟瑞海沟通使用 hbStatus 如果订单没有调用成功状态为空 为空代表没用调用过
            if (StringUtils.isEmpty(bankStageOrderBo.getHbStatus())) {
                focusLoanCoreService.toTFBSynPayConfirmReq(newCreateOrderReq, orderInfoLcBo, input, lendApplyBo);
            }
        }
        flowTransfer.setNewCreateOrderReq(null);
        flowTransfer.setOrderInfoLcBo(null);
        return createSuccessProcessResult();
    }
}
