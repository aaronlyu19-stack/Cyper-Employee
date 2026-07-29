package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.ProcessingStageOrderLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author handian
 * @Date 2022/4/7 16:30
 * @Description:
 */
@Service
public class ProcessingStageOrderDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<ProcessingStageOrderLendApplyPredicateInput> {


    @Autowired
    private ILendApplyService lendApplyService;

    @Override
    public ProcessingStageOrderLendApplyPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        ProcessingStageOrderLendApplyPredicateInput input = new ProcessingStageOrderLendApplyPredicateInput();
        assembleCommonForInput(context, input);
        input.setLendType(context.getInput().getLendType());
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(ProcessingStageOrderLendApplyPredicateInput input) {
        if (!LendTypeCode.isLightPreLoan(input.getLendType())) {
            return buildPredicateOutputForPass();
        }
        if (lendApplyService.countLightPreLoanNotTerminal(input.getCommonInput().getUid()) > 0) {
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.EXISTS_OTHER_PRECESSING_ORDER_ERROR);
        }
        return buildPredicateOutputForPass();
    }
}
