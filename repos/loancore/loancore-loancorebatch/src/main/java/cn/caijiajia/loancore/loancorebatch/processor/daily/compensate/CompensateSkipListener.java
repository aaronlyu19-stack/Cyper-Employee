package cn.caijiajia.loancore.loancorebatch.processor.daily.compensate;

import cn.caijiajia.loancore.loancorebatch.DefaultBatchSkipListener;
import cn.caijiajia.loancore.loancorebatch.context.CompensateContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.ProcessData;

/**
 * 日切丢弃记录处理
 *
 * @author zfl
 * @date 2024/10/31 16:08
 */
public class CompensateSkipListener extends DefaultBatchSkipListener<CompensateContext, CompensateContext> {

    @Override
    public String geyBizKey(ProcessData<CompensateContext, CompensateContext> processData, Throwable t) {
        CompensateContext readData = processData.getReadData();
        return readData.getLoanDO().getId() + StringPool.UNDERSCORE + readData.getLoanDO().getUid();
    }
}
