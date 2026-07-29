package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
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
 * @date 2025/5/20 4:13 PM
 */
@Component
public class RepayPreHandleProcessor extends BaseRepayProcessor<RepayContext> {
    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        final RepayBO repayBO = context.getRepayBO();
        // 加载订单和分期
        final Map<String, LoanBO> loanMap = context.getLoanMap();
        final Map<String, List<TermBO>> termMap = context.getTermMap();
        // 还款参数校验
        RepayUtilService.repayCommonCheck(loanMap, termMap, repayBO);
        return ExecuteStatus.CONTINUE;
    }

}
