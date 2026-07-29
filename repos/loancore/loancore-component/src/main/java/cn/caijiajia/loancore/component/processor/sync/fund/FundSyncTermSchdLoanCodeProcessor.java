package cn.caijiajia.loancore.component.processor.sync.fund;

import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.processor.sync.SyncTermSchdLoanCodeProcessor;
import org.springframework.stereotype.Component;

@Component
public class FundSyncTermSchdLoanCodeProcessor extends SyncTermSchdLoanCodeProcessor {

    @Override
    protected LoanEventEnum loanEventEnum(){
        return LoanEventEnum.DUE_ADJUST;
    }
}
