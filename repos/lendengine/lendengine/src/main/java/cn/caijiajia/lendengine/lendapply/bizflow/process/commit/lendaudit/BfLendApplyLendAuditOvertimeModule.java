package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.lendaudit;

import cn.caijiajia.applycenter.common.constant.cutline.CutLineModeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * 风控审核超时处理
 * 记录超时日志；订单断直连模式修改；
 *
 * @author 付晓飞
 * @date 2024/1/8 5:32 下午
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_AUDIT_OVERTIME)
public class BfLendApplyLendAuditOvertimeModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;

    @Autowired
    private ILendApplyService lendApplyService;

    @Override
    @SuppressWarnings("DuplicatedCode")
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 1. 记录超时日志
        Optional<String> loanAuditEnumStr = BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME_PHASE);
        LoanAuditEnum loanAuditEnum = loanAuditEnumStr.isPresent() ? LoanAuditEnum.valueOf(loanAuditEnumStr.get()) : null;
        lendEngineLogSupport.saveForCutlineLendAuditOvertime(context.getLendApplyBo().getLendApplyNo(), loanAuditEnum);
        // 2. 订单转换
        lendApplyService.updateCutLineMode(context.getLendApplyBo().getLendApplyNo(), CutLineModeEnum.NORMAL_MODE.name());
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME);
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.CUTLINE_LOAN_AUDIT_OVERTIME_PHASE);
        return createSuccessProcessResult();
    }


}
