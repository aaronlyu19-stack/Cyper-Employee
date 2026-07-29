package cn.caijiajia.loancore.component.processor.lend.fund;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.lend.LendIncomeLoanCodeProcessor;
import org.springframework.stereotype.Component;

@Component
public class FundLendIncomeLoanCodeProcessor extends LendIncomeLoanCodeProcessor {
    @Override
    protected LoanEventEnum loanEventEnum() {
        return LoanEventEnum.LEND;
    }
}
