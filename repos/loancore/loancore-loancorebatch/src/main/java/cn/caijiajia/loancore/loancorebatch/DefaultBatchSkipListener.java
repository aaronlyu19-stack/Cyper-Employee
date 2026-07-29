package cn.caijiajia.loancore.loancorebatch;

import cn.caijiajia.loancore.dal.dao.domain.BatchSkipRecordDO;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepoProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import cn.caijiajia.loancore.springbatch.ext.processor.BatchSkipListener;
import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.BatchStatus;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author zfl
 * @date 2024/9/24 15:21
 */
public abstract class DefaultBatchSkipListener<T, R> extends BatchSkipListener {
    //    @Value("#{stepExecution}")
//    protected StepExecution stepExecution;
    @Autowired
    private DailyRepositoryProxy dailyRepositoryProxy;
    @Autowired
    private BatchJobDataRepoProxy batchJobDataRepoProxy;

    private final Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);

    public abstract String geyBizKey(ProcessData<T, R> processData, Throwable t);

    @Override
    public void exceptionHandMethod(Object item, Throwable t) {
        ProcessData<T, R> processData = (ProcessData<T, R>) item;

        // ~ 更新游标位置
        BatchJobData batchJobData = new BatchJobData();
        batchJobData.setPosition(processData.getPosition());
        batchJobData.setFileSize(processData.getFileSize());
        batchJobData.setShardNum(processData.getShardNum());
        batchJobData.setId(processData.getBatchJobDateId());
        batchJobDataRepoProxy.doneBatchJobData(Lists.newArrayList(batchJobData));

        // ~ 获取业务key
        String bizKey = geyBizKey(processData, t);
        if (Objects.isNull(bizKey)) {
            return;
        }
        // ~ 保存丢弃记录
        BatchSkipRecordDO batchSkipRecordDO = buildBatchSkipRecordDO(t, processData, bizKey);
        dailyRepositoryProxy.skipRecord(batchSkipRecordDO);

        // ~ 处理业务异常
        handleBusinessException(processData, t);
    }

    /**
     * 处理业务异常
     * 
     * @param processData 上下文
     * @param t 异常信息
     */
    protected void handleBusinessException(ProcessData<T, R> processData, Throwable t){
        return;
    }


    /**
     * 构建丢弃记录
     *
     * @param t           异常信息
     * @param processData 上下文
     * @param bizKey      业务键
     * @return 丢弃记录
     */
    private BatchSkipRecordDO buildBatchSkipRecordDO(Throwable t, ProcessData<T, R> processData, String bizKey) {
        return new BatchSkipRecordDO().setJobExecutionId(stepExecution.getJobExecutionId())
                .setStepExecutionId(stepExecution.getId())
                .setStepName(stepExecution.getStepName())
                .setSkipReason(t.toString().length() > 1000 ? t.toString().substring(0, 1000) : t.toString())
                .setRetryStatus(BatchStatus.STARTING.name())
                .setJobDataId(processData.getBatchJobDateId())
                .setShardNum(processData.getShardNum())
                .setBizKey(bizKey);
    }
}
