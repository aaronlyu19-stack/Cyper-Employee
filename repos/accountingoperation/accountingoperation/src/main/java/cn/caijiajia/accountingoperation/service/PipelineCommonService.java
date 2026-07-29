package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.bo.PipelineJobConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.PipelineTaskEnum;
import cn.caijiajia.accountingoperation.domain.PipelineProcessInfo;
import cn.caijiajia.accountingoperation.domain.PipelineProcessInfoExample;
import cn.caijiajia.accountingoperation.domain.PipelineTaskInfo;
import cn.caijiajia.accountingoperation.domain.PipelineTaskInfoExample;
import cn.caijiajia.accountingoperation.mapper.PipelineProcessInfoMapper;
import cn.caijiajia.accountingoperation.mapper.PipelineTaskInfoMapper;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Created by chenjiongqiang on 2017/8/10.
 */
@Service
@Slf4j
public class PipelineCommonService {

    @Autowired
    private Configs configs;

    @Autowired
    private TaskExecutor taskExecutor;

    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;

    @Autowired
    private PipelineTaskInfoMapper pipelineTaskInfoMapper;

    @Autowired
    private PipelineProcessInfoMapper pipelineProcessInfoMapper;

    private static final List<String> INIT_AND_PAUSED_PIPELINE_LIST = Lists.newArrayList(PipelineExecStatus.INIT.toString(), PipelineExecStatus.PAUSED.toString());

    private static final List<String> PIPELINE_RETRY_TASK_LIST
            = Lists.newArrayList(PipelineTaskEnum.OFFLINE_REPAY_WORK_ORDER.toString(),
            PipelineTaskEnum.RECREATE_WORK_ORDER.toString());

    public void retryTask() {
        PipelineJobConfigBo configBo = configs.getPipelineJobConfigBo();
        int taskMax = configBo.getPipelineRetryMax() == null ? 200 : configBo.getPipelineRetryMax();
        int threadNum = configBo.getPipelineThreadNum() == null ? 10 : configBo.getPipelineThreadNum();

        PipelineTaskInfoExample example = new PipelineTaskInfoExample();
        example.createCriteria().andExecStatusIn(INIT_AND_PAUSED_PIPELINE_LIST).andNameIn(PIPELINE_RETRY_TASK_LIST);
        example.setOrderByClause("updated_at DESC limit " + taskMax);
        List<PipelineTaskInfo> taskList = pipelineTaskInfoMapper.selectByExampleWithBLOBs(example);
        if (CollectionUtils.isNotEmpty(taskList)) {
            processTask(taskList, threadNum);
        }

    }

    private void processTask(List<PipelineTaskInfo> taskInfoList, int threadNum) {
        ConcurrentLinkedQueue<PipelineTaskInfo> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(taskInfoList);

        if (threadNum > 1) {
            CountDownLatch latch = new CountDownLatch(threadNum);
            for (int j = 0; j < threadNum; j++) {
                try {
                    taskExecutor.execute(new RetryTaskThread(queue, latch));
                } catch (RejectedExecutionException ex) {
                    log.warn("taskExecutor reject task");
                    latch.countDown();
                }
            }
            try {
                latch.await(600, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                log.error("latch error", e);
            }
        } else {
            new RetryTaskThread(queue).run();
        }
    }

    public List<PipelineProcessInfo> queryWithTaskNos(List<String> serials) {
        PipelineProcessInfoExample example = new PipelineProcessInfoExample();
        example.createCriteria().andTaskSerialIn(serials);
        return pipelineProcessInfoMapper.selectByExample(example);
    }

    private class RetryTaskThread implements Runnable {

        private ConcurrentLinkedQueue<PipelineTaskInfo> queue;

        private CountDownLatch latch;

        RetryTaskThread(ConcurrentLinkedQueue<PipelineTaskInfo> queue, CountDownLatch latch) {
            this.queue = queue;
            this.latch = latch;
        }

        RetryTaskThread(ConcurrentLinkedQueue<PipelineTaskInfo> queue) {
            this.queue = queue;
        }

        @Override
        public void run() {
            PipelineTaskInfo task;
            try {
                while ((task = queue.poll()) != null) {
                    try {
                        log.info("loan.pipeline_retry {}",task.getSerial());
                        pipelineTaskFactory.restoreTaskFromDatabase(task.getSerial()).run();
                    } catch (Exception e) {
                        log.error("loan.pipeline_retry error {} " ,task.getSerial(), e);
                    }
                }
            } catch (Exception e) {
                log.error("loan.pipeline_retry 线程失败", e);
            } finally {
                if (latch != null) {
                    latch.countDown();
                }
            }
        }
    }
}
