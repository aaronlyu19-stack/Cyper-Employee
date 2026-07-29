package cn.caijiajia.loancore.loancorebatch.processor.daily.summary;

import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.SummaryContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zfl
 * @date 2024/11/1 10:56
 */
public class SummaryDataItemProcess extends AbstractBatchJobDataItemProcess<SummaryContext, SummaryContext> {

    @Autowired
    private LoanInfoService loanInfoService;
    @Override
    protected SummaryContext doProcess(SummaryContext summaryContext) {
        loanInfoService.loadSummaryContext(summaryContext.getUid(),summaryContext);
        return summaryContext;
    }
}
