package cn.caijiajia.loancore.springbatch.data;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Slf4j
@Component
public class BatchJobDataRepoProxy {
    @Autowired
    private BatchJobDataRepo batchJobDataRepo;


    public BatchJobData takeInitJobData(long instanceId, String hostIp, String stepName, String shardNum,
                                        Integer takeSize) {

        List<BatchJobData> batchJobDataList = batchJobDataRepo.findByJobInstanceId(instanceId, Lists.newArrayList(BatchJobProcessStatus.INIT), takeSize, stepName, shardNum);
        if (CollectionUtils.isEmpty(batchJobDataList)) {
            return null;
        }
        BatchJobData jobData = batchJobDataList.get(0);
        boolean result = batchJobDataRepo.takeData(jobData.getId(), BatchJobProcessStatus.INIT, hostIp,
                BatchJobProcessStatus.PROCESSING, shardNum);
        if (result) {
            jobData.setProcessStatus(BatchJobProcessStatus.PROCESSING);
            jobData.setProcessMessage(BatchJobDataConstants.EMPTY);
        }else{
            jobData = takeInitJobData(instanceId, hostIp, stepName, shardNum, takeSize);
        }
        return jobData;

    }

    public int doneBatchJobData(List<BatchJobData> batchJobData) {
        return batchJobData.stream().mapToInt(it -> {
            BatchJobProcessStatus postStatus = BatchJobProcessStatus.PROCESSING;
            if (it.getPosition().equals(it.getFileSize())) {
                postStatus = BatchJobProcessStatus.DONE;
            }
             return batchJobDataRepo.updateDataStatus(it.getId(), BatchJobProcessStatus.PROCESSING, postStatus, BatchJobDataConstants.EMPTY, it.getShardNum(), it.getPosition().intValue());
        }).sum();
    }

}
