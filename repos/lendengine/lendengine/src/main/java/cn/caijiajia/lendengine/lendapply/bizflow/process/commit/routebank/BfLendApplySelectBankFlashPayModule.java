package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.BizPredicateEnum;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankFlashPayService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_SELECT_BANK_FLASH_PAY)
public class BfLendApplySelectBankFlashPayModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private SelectBankFlashPayService selectBankFlashPayService;

    @Autowired
    private BfBizCommonResolver bfBizCommonResolver;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        // 从第二次开始，尝试获取定价
        if (BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY).orElse(Boolean.FALSE)) {
            bfBizCommonResolver.refreshPricingAndFeeRate(input, lendApplyBo);
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.FALSE);
        Boolean dcpReselectBank = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.DCP_RESELECT_BANK_INFO).orElse(null);
        SimpleLendApplyPredicateOutputWithTrace output = loanMapService.selectDcpBank(
                () -> selectBankFlashPayService.selectBankDcp(input, lendApplyBo, processContext),
                input.getUid(), input.getBizSerial(), Boolean.TRUE.equals(dcpReselectBank));
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        bankInfo.setValid(output.isValid());
        if (!output.isValid()) {
            LeLogMonitor.bfModuleDataCheckBlocked(BizPredicateEnum.SELECTED_BANK, fetchDeclaration(), processContext, output.getLendBasePredicate(), output.getBlockScenePayload());
            throw ExceptionUtils.newClientException(ErrorRspCode.ROUTE_BANK_CHECK_EXCEPTION, bankInfo.getBank() + " - " + bankInfo.getAssetId());
        }
        lendRecordDataBo.setBank(bankInfo.getBank());
        lendRecordDataBo.setAssetId(bankInfo.getAssetId());
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
        return createSuccessProcessResult();
    }
}
