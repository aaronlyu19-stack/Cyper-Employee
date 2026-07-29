package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.datacheck.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowResponseUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.BizPredicateEnum;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.*;
import cn.caijiajia.lendengine.lendapply.service.predicate.service.LendApplyPredicateService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplyDataCheckCommonModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected BankCompleteByFundConfigDefender bankCompleteByFundConfigDefender;

    @Autowired
    protected LendAmountByProductDefender lendAmountByProductDefender;

    @Autowired
    protected CouponDefender couponDefender;

    @Autowired
    protected UserInfoDefender userInfoDefender;

    @Autowired
    protected MinLendAmountDefender minLendAmountDefender;

    @Autowired
    protected UserAuditStatusDefender userAuditStatusDefender;

    @Autowired
    protected LendAmountLegalityDefender lendAmountLegalityDefender;

    @Autowired
    protected LendAmountAvailableLimitDefender lendAmountAvailableLimitDefender;

    @Autowired
    protected UserAccountDefender userAccountDefender;

    @Autowired
    protected BlockedDefender blockedDefender;

    @Autowired
    protected CardDefender cardDefender;

    @Autowired
    protected RepayAnyDefender repayAnyDefender;

    @Autowired
    protected StageDefender stageDefender;

    @Autowired
    protected PreCardIdDefender preCardIdDefender;
    @Autowired
    protected LendApplyPredicateService lendApplyPredicateService;
    @Autowired
    protected LimitAccountFrozenDefender limitAccountFrozenDefender;
    @Autowired
    protected ProcessingStageOrderDefender processingStageOrderDefender;
    @Autowired
    protected FundStageFeeRateDefender fundStageFeeRateDefender;
    @Autowired
    protected FundFeeLimitDefender fundFeeLimitDefender;
    @Autowired
    protected DataNotNullDefender dataNotNullDefender;
    @Autowired
    protected FlowTraceProxyUtil flowTraceProxyUtil;
    @Autowired
    protected LoanMapService loanMapService;
    @Autowired
    protected UserRealNameDefender userRealNameDefender;
    @Autowired
    protected EquityHoldDefender equityHoldDefender;
    @Autowired
    private Configs configs;

    /**
     * 获取指定的校验节点列表
     *
     * @return 获取校验节点列表
     */
    protected abstract List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> fetchPredicateServiceList();


    /**
     * 添加动态视图埋点
     */
    protected void fillLoanMapService(LendApplyCommitInput input, String type, String checkName) {
        if (LendEngineServiceMapConstant.QUIT.equalsIgnoreCase(type)) {
            loanMapService.validateFundParameterQuit(input.getUid(), input.getBizSerial(), checkName);
        }
        if (LendEngineServiceMapConstant.VALID.equalsIgnoreCase(type)) {
            loanMapService.validateFundParameterValid(input.getUid(), input.getBizSerial(), checkName);
        }
    }

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        fillLoanMapService(context.getInput(), LendEngineServiceMapConstant.VALID, "start");
        List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> predicateServiceList = flowTraceProxyUtil.getBean(this.getClass()).fetchPredicateServiceList();
        for (ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput> predicateService : predicateServiceList) {
            fillLoanMapService(context.getInput(), LendEngineServiceMapConstant.VALID, predicateService.getClass().getSimpleName());
            if (specialPredicateService(context, predicateService)) {
                continue;
            }
            SimpleLendApplyPredicateOutput predicateOutput = lendApplyPredicateService.simplePredicate(predicateService, context);
            if (predicateOutput.isValid()) {
                continue;
            }
            BizFlowResponseUtils.assembleSceneForBlock(context, predicateOutput.getBlockScenePayload());
            LeLogMonitor.bfModuleDataCheckBlocked(BizPredicateEnum.LEND_APPLY_DATA_CHECK, fetchDeclaration(), processContext, predicateService, predicateOutput.getBlockScenePayload());
            fillLoanMapService(context.getInput(), LendEngineServiceMapConstant.QUIT, predicateService.getClass().getSimpleName());
            return createErrorProcessResultWithMonitor(processContext, predicateOutput.getBlockScenePayload().getErrorMessage());
        }
        return createSuccessProcessResult();
    }

    private boolean specialPredicateService(LendApplyCommitContext context, ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput> predicateService) {
        return predicateService instanceof UserAuditStatusDefender;
    }
}
