package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanChangeBO;
import cn.caijiajia.loancore.component.processor.repay.BaseRepayProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/20 4:53 PM
 */
@Component
public class JointMergeRepayProcessor extends BaseRepayProcessor<RepayContext> {

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        Map<String, List<LoanChangeBO>> subRepayIncomeResult = context.getSubRepayBO().getSubRepayIncomeResult();
        List<LoanChangeBO> subRepayAdjustResult = context.getSubRepayBO().getSubRepayAdjustResult();
        // 合并为主借据入账结果
        // 应还调整结果
        List<LoanChangeBO> mainRepayAdjustResult = RepayUtilService.mergeLoanChangeBOS(subRepayAdjustResult, context.getLoanMap(), context.getTermMap());
        // 实还结果
        Map<String, List<LoanChangeBO>> mainRepayIncomeResult = RepayUtilService.transferMainIncomeResult(subRepayIncomeResult,context.getLoanMap(), context.getTermMap());
        context.setRepayAdjustResult(mainRepayAdjustResult);
        context.setRepayIncomeResult(mainRepayIncomeResult);
        return ExecuteStatus.CONTINUE;
    }

}
