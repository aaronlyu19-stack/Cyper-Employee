package cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.CompensateFileContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;

/**
 * 代偿文件读取
 * @description: CompensateFileDataItemReader
 * @author: zfl
 * @create: 2025-09-07 14:48
 **/

public class CompensateFileDataItemReader  extends AbstractBatchJobDataItemFileReader<CompensateFileContext, CompensateFileContext> {

    /**
     * RepayFileDataItemReader
     *
     * @param theadNum 线程数
     * @param podNum   分片数
     */
    public CompensateFileDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }

    @Override
    protected CompensateFileContext transform(String key, BatchJobData jobData) {
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "还款文件获取数据key失败");

        String id = split[0];
        String uid = split[1];
        CompensateFileContext context = new CompensateFileContext();
        context.setId(id);
        context.setUid(uid);
        return context;
    }
}