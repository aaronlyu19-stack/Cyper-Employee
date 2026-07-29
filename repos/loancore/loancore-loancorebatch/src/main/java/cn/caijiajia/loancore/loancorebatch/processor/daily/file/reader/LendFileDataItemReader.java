package cn.caijiajia.loancore.loancorebatch.processor.daily.file.reader;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.loancorebatch.context.LendFileContext;
import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.ext.processor.reader.file.AbstractBatchJobDataItemFileReader;

/**
 * 放款文件Reader
 *
 */
public class LendFileDataItemReader extends AbstractBatchJobDataItemFileReader<LendFileContext, LendFileContext> {

    /**
     * LendFileDataItemReader
     *
     * @param theadNum 线程数
     * @param podNum 分片数
     */
    public LendFileDataItemReader(Integer theadNum, Integer podNum) {
        super(theadNum, podNum);
    }

    @Override
    protected LendFileContext transform(String key, BatchJobData jobData) {
        String[] split = key.split(StringPool.COMMA);
        ExceptionUtils.checkArgument(split.length == 2, "放款文件获取数据key失败");

        String id = split[0];
        String uid = split[1];
        LendFileContext context = new LendFileContext();
        context.setId(id);
        context.setUid(uid);
        return context;
    }

}