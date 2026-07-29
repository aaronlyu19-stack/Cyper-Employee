package cn.caijiajia.loancore.loancorebatch.processor.daily.compensate;

import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.CompensateContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zfl
 * @date 2024/11/1 10:56
 */
public class CompensateDataItemProcess extends AbstractBatchJobDataItemProcess<CompensateContext, CompensateContext> {

    @Autowired
    private LoanInfoService loanInfoService;

    @Override
    protected CompensateContext doProcess(CompensateContext context) {
        loanInfoService.loadCompensateContext(context.getUid(), context.getBillNo(), context);
        return context;
    }
}
