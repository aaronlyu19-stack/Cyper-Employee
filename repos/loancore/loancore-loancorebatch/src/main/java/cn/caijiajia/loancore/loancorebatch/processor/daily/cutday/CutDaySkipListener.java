package cn.caijiajia.loancore.loancorebatch.processor.daily.cutday;

import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.CutDayContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * 日切丢弃记录处理
 *
 * @author zfl
 * @date 2024/10/31 16:08
 */
public class CutDaySkipListener extends DefaultBatchSkipListener<CutDayContext, CutDayContext> {

    @Override
    public String geyBizKey(ProcessData<CutDayContext, CutDayContext> processData, Throwable t) {
        CutDayContext readData = processData.getReadData();
        return readData.getLoanDO().getId() + StringPool.UNDERSCORE + readData.getLoanDO().getUid();
    }
}
