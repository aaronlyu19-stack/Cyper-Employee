package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.repay.RepayBO;
import cn.caijiajia.loancore.component.processor.repay.RepaySchdLoanCodeProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import org.springframework.stereotype.Component;

@Component
public class FundRepaySchdLoanCodeProcessor extends RepaySchdLoanCodeProcessor {
    @Override
    protected LoanEventEnum loanEventEnum(RepayIncomeContext context){
        RepayBO repayBO = context.getRepayBO();
        if (repayBO.getLoanEventEnum() != null) {
            return repayBO.getLoanEventEnum();
        }
        return LoanEventEnum.SETTLEMENT;
    }

}
