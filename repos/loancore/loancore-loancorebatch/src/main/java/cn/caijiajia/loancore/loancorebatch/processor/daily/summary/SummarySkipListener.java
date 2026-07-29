package cn.caijiajia.loancore.loancorebatch.processor.daily.summary;

import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.SummaryContext;
import cn.caijiajia.loancore.springbatch.data.ProcessData;

/**
 * 汇总丢弃记录处理
 *
 * @author zfl
 * @date 2024/10/31 16:08
 */
public class SummarySkipListener extends DefaultBatchSkipListener<SummaryContext, SummaryContext> {

    @Override
    public String geyBizKey(ProcessData<SummaryContext, SummaryContext> processData, Throwable t) {
        SummaryContext readData = processData.getReadData();
        return readData.getSummaryDO().getUid();
    }
}
