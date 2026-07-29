package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.BizPredicateEnum;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutputWithTrace;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.impl.BfBizCommonResolver;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankHeavyAssetService;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplySelectBankHeavyAssetCommonModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private SelectBankHeavyAssetService selectBankHeavyAssetService;

    @Autowired
    private BfBizCommonResolver bfBizCommonResolver;

    @Autowired
    private LoanMapService loanMapService;

    protected abstract SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context);

    protected abstract String selectBankScene();


    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        if (null != input) {
            FlowTraceContextThreadLocal.addUid(input.getUid());
            FlowTraceContextThreadLocal.addNo(input.getBizSerial());
        }
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        // 从第二次开始，尝试获取定价
        if (BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY).orElse(Boolean.FALSE)) {
            bfBizCommonResolver.refreshPricingAndFeeRate(input, lendApplyBo);
        }
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.TRUE);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS);

        SimpleLendApplyReselectBankDecideOutput bankDecideOutput = decideStopPolling(context);

        if (bankDecideOutput.isStopPolling()) {
            log.info("selectBankHeavyAsset: bizSerial-{}, reason-{}", input.getBizSerial(), bankDecideOutput.getStopPollingReason());
            lendApplyBo.fetchBankRoute().setStopPollingReason(bankDecideOutput.getStopPollingReason());
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.FALSE);
            boolean decisionFailed = Boolean.TRUE.equals(BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND).orElse(null));
            if (Boolean.TRUE.equals(decisionFailed)) {
                loanMapService.fundValidateStrategyQuit(input.getUid(), input.getBizSerial());
            }
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
            return createSuccessProcessResult();
        }

        Optional<BankSelectedResult> bankSelectedResult = selectBankHeavyAssetService.selectBankV3(input, lendApplyBo, selectBankScene());
        if (!bankSelectedResult.isPresent()) {
            lendApplyBo.fetchBankRoute().setStopPollingReason(ErrorRspCode.ROUTE_BANK_RESULT_EMPTY.getMsg());
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.FALSE);
            boolean decisionFailed = Boolean.TRUE.equals(BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND).orElse(null));
            if (Boolean.TRUE.equals(decisionFailed)) {
                loanMapService.fundValidateStrategyQuit(input.getUid(), input.getBizSerial());
            }
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
            return createSuccessProcessResult();
        }
        log.info("selectBankHeavyAsset: 重路由后失败资方列表-bizSerial-{}, failedBankList-{}", input.getBizSerial(), JSON.toJSONString(lendApplyBo.fetchBankRoute().getLendFailedBankList()));
        log.info("selectBankHeavyAsset: 重路由后新资方-bizSerial-{}, bank-{}, assetId-{}", input.getBizSerial(), bankSelectedResult.get().getBank(), bankSelectedResult.get().getAssetId());

        // 路由资方校验
        SimpleLendApplyPredicateOutputWithTrace selectBankOutput = selectBankHeavyAssetService.precessForAfterRouteBankV3HeavyAsset(input, lendApplyBo, bankSelectedResult.get());
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = lendApplyBo.fetchBankRoute().getBankInfo();
        bankInfo.setValid(selectBankOutput.isValid());
        if (!selectBankOutput.isValid()) {
            LeLogMonitor.bfModuleDataCheckBlocked(BizPredicateEnum.SELECTED_BANK, fetchDeclaration(), processContext, selectBankOutput.getLendBasePredicate(), selectBankOutput.getBlockScenePayload());
            lendApplyBo.fetchBankRoute().setStopPollingReason(selectBankOutput.getBlockScenePayload().getErrorMessage());
            // 资方校验失败，一律抛异常中断
            throw ExceptionUtils.newClientException(ErrorRspCode.ROUTE_BANK_CHECK_EXCEPTION, bankInfo.getBank() + " - " + bankInfo.getAssetId());
        }
        lendRecordDataBo.setBank(bankInfo.getBank());
        lendRecordDataBo.setAssetId(bankInfo.getAssetId());
        lendApplyBo.setFundLendMode(bankInfo.getFundLendMode());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.RESELECT_BANK_SUCCESS, Boolean.TRUE);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
        return createSuccessProcessResult();
    }
}
