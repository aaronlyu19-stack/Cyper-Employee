package cn.caijiajia.loancore.springbatch.ext.processor;

import cn.caijiajia.loancore.springbatch.config.StringPool;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepoProxy;
import cn.caijiajia.loancore.springbatch.data.ProcessData;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractBatchJobDataItemWriter<T, R> implements ItemWriter<ProcessData<T, R>> {
    @Autowired
    private BatchJobDataRepoProxy batchJobDataRepoProxy;


    @Value("#{stepExecution}")
    protected StepExecution stepExecution;


    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void write(List<? extends ProcessData<T, R>> list) {

        try {
            List<R> writeDataList = list.stream()
                    .map(ProcessData::getWriteDate).collect(Collectors.toList());
            doWrite(writeDataList);
            Map<String, ? extends List<? extends ProcessData<T, R>>> listMap = list.stream()
                    .collect(Collectors.groupingBy(a -> a.getShardNum() + StringPool.COLON + a.getBatchJobDateId()));

            List<BatchJobData> batchJobDataList = Lists.newArrayList();
            listMap.forEach(
                    (k, v) -> {
                        OptionalLong max = v.stream().mapToLong(ProcessData::getPosition).max();
                        ProcessData<T, R> processData = v.get(0);
                        BatchJobData batchJobData = new BatchJobData();
                        batchJobData.setPosition(max.getAsLong());
                        batchJobData.setFileSize(processData.getFileSize());
                        batchJobData.setShardNum(processData.getShardNum());
                        batchJobData.setId(processData.getBatchJobDateId());
                        batchJobDataList.add(batchJobData);
                        log.info("【cut_day】,CutDayDataItemWriter,当前执行shard_num:{},tableIndex:{},position:{},执行器:{},fileSize:{}", batchJobData.getShardNum(), batchJobData.getTableIndex(),
                                batchJobData.getPosition(), stepExecution == null ? "" : stepExecution.getStepName(), batchJobData.getFileSize());
                    }
            );
            log.info("【cut_day】,CutDayDataItemWriter,当此保存数量:{},执行器:{}", CollectionUtils.isEmpty(writeDataList) ? 0 : writeDataList.size(),
                    stepExecution == null ? "" : stepExecution.getStepName());
            int i = batchJobDataRepoProxy.doneBatchJobData(batchJobDataList);
            log.info("变更行数:{}", i);
        } catch (Exception e) {
            log.error("write error", e);
            throw e;
        }
    }

    protected abstract void doWrite(List<? extends R> list);

}