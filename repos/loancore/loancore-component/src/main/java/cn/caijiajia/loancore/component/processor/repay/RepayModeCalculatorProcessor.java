package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.bo.repay.RepayLoanBO;
import cn.caijiajia.loancore.component.processor.repay.context.RepayContext;
import cn.caijiajia.loancore.component.service.repay.RepayUtilService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * <pre>
 * 计算还款模式
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Component
public class RepayModeCalculatorProcessor extends BaseRepayProcessor<RepayContext> {

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        // 还款模式计算 http://wiki.caijj.net/pages/viewpage.action?pageId=313979081
        RepayBO repayBO = context.getRepayBO();
        for (RepayLoanBO repayLoanBO : repayBO.getRepayLoanList()) {
            Map<RepaySceneEnum, Set<Integer>> repaySceneEnumSetMap = RepayUtilService.repaySceneEnum(repayLoanBO.getRepayTermList(),
                    context.getCurrentTermMap().get(repayLoanBO.getBillNo()),
                    repayBO.getRepayDay());
            repaySceneEnumSetMap.forEach((key, termNos) ->
                repayLoanBO.getRepayTermList().stream().filter(term -> termNos.contains(term.getTermNo()))
                        .forEach(term -> term.setRepaySceneEnum(key)));
        }
        return ExecuteStatus.CONTINUE;
    }
}
