package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author zfl
 * @date 2025/2/24 11:15
 */
public class LoadCutDayDataProcess extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {
    @Autowired
    private LoanInfoService loanInfoService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        return loanInfoService.loadCutDayContext(cutDayContext, cutDayContext.getUid(), cutDayContext.getId());
    }
}
