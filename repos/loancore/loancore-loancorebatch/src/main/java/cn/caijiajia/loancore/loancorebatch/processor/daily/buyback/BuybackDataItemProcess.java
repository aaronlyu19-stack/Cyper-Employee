package cn.caijiajia.loancore.loancorebatch.processor.daily.buyback;

import cn.caijiajia.loancore.loancorebatch.LoanInfoService;
import cn.caijiajia.loancore.loancorebatch.context.BuybackContext;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemProcess;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 回购数据加载
 */
public class BuybackDataItemProcess extends AbstractBatchJobDataItemProcess<BuybackContext, BuybackContext> {

    @Autowired
    private LoanInfoService loanInfoService;

    @Override
    protected BuybackContext doProcess(BuybackContext context) {
        loanInfoService.loadBuybackContext(context.getUid(), context.getBillNo(), context);
        return context;
    }
}
