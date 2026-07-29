package cn.caijiajia.loancore.test;

import cn.caijiajia.SpringBatchBaseTest;
import cn.caijiajia.loancore.springbatch.data.BatchJobData;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepo;
import cn.caijiajia.loancore.springbatch.data.BatchJobDataRepoProxy;
import cn.caijiajia.loancore.springbatch.data.BatchJobProcessStatus;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;

public class BatchJobDataRepoTest extends SpringBatchBaseTest {

    @Autowired
    private BatchJobDataRepo batchJobDataRepo;
    @Autowired
    private BatchJobDataRepoProxy batchJobDataRepoProxy;

    @Test
    public void crud() {
        List<BatchJobData> jobData = Lists.newArrayList();
        jobData.add(new BatchJobData().setJobInstanceId(1L)
                .setJobName("test")
                .setShardNum("1")
                .setNo(UUID.randomUUID().toString())
                .setFilePath("").setDataKeys("1,2,3,4")
                .setProcessStatus(BatchJobProcessStatus.INIT)
                .setProcessMessage("")
                .setHostInfo("")
                .setPosition(1L)
                .setShardNum("ds_0")
                .setStepName("slaveStepNew")
                .setTableIndex("1")
                .setFileSize(100L)
                .setJpaVersion(0L));
        jobData.add(new BatchJobData().setJobInstanceId(1L)
                .setJobName("test")
                .setShardNum("1")
                .setNo(UUID.randomUUID().toString())
                .setFilePath("").setDataKeys("1,2,3,4")
                .setProcessStatus(BatchJobProcessStatus.INIT)
                .setProcessMessage("")
                .setHostInfo("d")
                .setTableIndex("1")
                .setShardNum("ds_0")
                .setStepName("slaveStepNew")
                .setPosition(1L)
                .setFileSize(100L)
                .setJpaVersion(0L));
        batchJobDataRepo.batchInsert(jobData);

        List<BatchJobData> byJobInstanceId = batchJobDataRepo.findByJobInstanceId(1L, Lists.newArrayList(BatchJobProcessStatus.INIT), 2, "slaveStepNew", "ds_0");
        Assert.assertTrue(byJobInstanceId.size() == 2);

        int b = batchJobDataRepo.updateDataStatus(byJobInstanceId.get(0).getId(), BatchJobProcessStatus.INIT, BatchJobProcessStatus.DONE, "", "ds_0", 1);

        byJobInstanceId = batchJobDataRepo.findByJobInstanceId(1L, Lists.newArrayList(BatchJobProcessStatus.DONE), 2, "slaveStepNew", "ds_0");
        Assert.assertTrue(byJobInstanceId.size() == 1);

    }
}
