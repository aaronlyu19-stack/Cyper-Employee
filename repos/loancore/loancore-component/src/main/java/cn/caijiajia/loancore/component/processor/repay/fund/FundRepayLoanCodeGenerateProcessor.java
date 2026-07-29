package cn.caijiajia.loancore.component.processor.repay.fund;

import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.repay.RepayLoanCodeGenerateProcessor;
import cn.caijiajia.loancore.component.processor.repay.context.RepayIncomeContext;
import org.springframework.stereotype.Component;

/**
 * 资金还款入账账务码产出
 * 包含:实结合应结
 *
 * @author wangtaotao
 */
@Component
public class FundRepayLoanCodeGenerateProcessor extends RepayLoanCodeGenerateProcessor {

    @Override
    protected LoanEventEnum loanEventEnum(RepayIncomeContext context){
        if (context.getRepayBO().getLoanEventEnum() != null) {
            return context.getRepayBO().getLoanEventEnum();
        }
        if(context.getRepayBO().getSchdActual() == Indicator.Y){
            return  LoanEventEnum.REPAY;
        }
        return LoanEventEnum.SETTLEMENT;
    }

}
