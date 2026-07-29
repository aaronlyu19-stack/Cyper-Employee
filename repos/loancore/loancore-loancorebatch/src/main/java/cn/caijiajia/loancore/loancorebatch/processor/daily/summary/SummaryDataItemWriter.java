package cn.caijiajia.loancore.loancorebatch.processor.daily.summary;

import cn.caijiajia.loancore.loancorebatch.context.SummaryContext;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.springbatch.ext.processor.AbstractBatchJobDataItemWriter;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据统计写入
 *
 * @author zfl
 * @date 2024/11/1 11:24
 */
@Component
public class SummaryDataItemWriter extends AbstractBatchJobDataItemWriter<SummaryContext, SummaryContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;


    @Override
    protected void doWrite(List<? extends SummaryContext> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        // ~ 统计账户
        list.forEach(summaryContext -> {
            summaryContext.getAccountDOs()
                    .forEach(accountDO -> accountRepositoryProxy.statAccount(accountDO.getUid(), accountDO.getAccountNo()));
            // ~ 统计客户
            accountRepositoryProxy.statCustomerSummary(summaryContext.getSummaryDO().getUid(), summaryContext.getSummaryDO().getCustomerNo());
        });

    }
}
