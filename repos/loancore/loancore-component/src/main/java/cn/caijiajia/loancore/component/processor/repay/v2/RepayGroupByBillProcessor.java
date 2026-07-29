package cn.caijiajia.loancore.component.processor.repay.v2;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanTypeEnum;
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
 * @date 2025/5/20 2:17 PM
 */
@Component
public class RepayGroupByBillProcessor extends BaseRepayProcessor<RepayContext> {

    @Override
    protected ExecuteStatus doProcess(RepayContext context) {
        Map<LoanTypeEnum, List<String>> billMapByLoanType = RepayUtilService.groupBillByType(context.getLendConfigMap());
        context.setBillMapByLoanType(billMapByLoanType);
        return ExecuteStatus.CONTINUE;
    }



}
