package cn.caijiajia.loancore.component.processor.logincome.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanExtDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description: RepayDataLoadProcessor
 * @author: zfl
 * @create: 2026-01-16 17:46
 **/
@Component
public class LogRepayDataLoadProcessor extends BaseCommonProcessor<LogIncomeContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    @Override
    protected ExecuteStatus doProcess(LogIncomeContext context) {
        LoanExtDO loanExtDO = context.getLoanExtDO();
        if(loanExtDO == null){
            loanExtDO = loanQueryService.findLoanExt(context.getUid(), context.getBillNo());
            context.setLoanExtDO(loanExtDO);
        }
        return ExecuteStatus.CONTINUE;
    }
}
