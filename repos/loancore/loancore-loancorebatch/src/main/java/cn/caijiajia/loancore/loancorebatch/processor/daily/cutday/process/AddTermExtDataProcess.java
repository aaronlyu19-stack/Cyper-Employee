package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday.process;

import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 添加分期扩展信息节点
 * @description: AddTermExtDataProcess
 * @author: zfl
 * @create: 2026-01-11 11:24
 **/

public class AddTermExtDataProcess  extends AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext> {
    @Autowired
    private LoanInfoService loanInfoService;

    @Override
    protected CutDayContext doProcess(CutDayContext cutDayContext) {
        loanInfoService.addTermExt(cutDayContext);
        return cutDayContext;
    }
}
