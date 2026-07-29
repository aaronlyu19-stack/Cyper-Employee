package cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.RepayFileContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;

/**
 * 还款文件Reader
 *
 */
public class RepayFileDataItemReader extends AbstractBatchJobDataItemFileReader<RepayFileContext, RepayFileContext> {

    /**
     * RepayFileDataItemReader
     *
     * @param theadNum 线程数
     * @param podNum 分片数
     */
    public RepayFileDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }

    @Override
    protected RepayFileContext transform(String key, BatchJobData jobData) {
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "还款文件获取数据key失败");

        String batchNo = split[0];
        String uid = split[1];
        RepayFileContext context = new RepayFileContext();
        context.setBatchNo(batchNo);
        context.setUid(uid);
        return context;
    }

}