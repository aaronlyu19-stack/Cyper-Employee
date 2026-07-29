package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.bizflow.util.LeBizFlowBizContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import static cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.dolend.BfLendApplyDecisionDoLendProceedModule.DECISION_ERROR_REASON;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_DECISION_DO_LEND_FAILED)
public class BfLendApplyDecisionDoLendFailedModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        LeBizFlowBizContextUtils.resetTimeContextBeforeDoLend(lendApplyBo.fetchTime());
        lendApplyBo.updateLendResultReason(BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.DECISION_DOCKING_DO_LEND_REASON).orElse(DECISION_ERROR_REASON));
        facadeLendApplySpecialRepository.updateLendDataForLendingSubmit(input, lendApplyBo.fetchLendRecordDataBo(), lendApplyBo.getLendResultReason());
        BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);

        // 轻资产轮询灰度
        processContext.getFacts().put(BizFlowConstants.LIGHT_RE_ROUTE_LENT_FLAG,
                LEGraySwitchUtil.isSwitchOn(
                        LEFunSwitchCode.LIGHT_RE_ROUTE_LENT_GRAY,
                        context.getInput().getUid(),
                        configs.getFunGraySwitchNew()));

        return createSuccessProcessResult();
    }
}
