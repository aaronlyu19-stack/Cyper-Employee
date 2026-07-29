package cn.caijiajia.loancore.loancorebatch.processor.daily.summary;

import cn.caijiajia.loancore.loancorebatch.context.SummaryContext;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * @author zfl
 * @date 2024/10/31 17:57
 */
public class SummaryDataItemReader extends AbstractBatchJobDataItemFileReader<SummaryContext, SummaryContext> {

    public SummaryDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }

    @Override
    protected SummaryContext transform(String key, BatchJobData jobData) {
        SummaryContext summaryContext = new SummaryContext();
        summaryContext.setUid(key);
        return summaryContext;
    }


}
