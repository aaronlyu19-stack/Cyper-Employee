package cn.caijiajia.hbloandeal.service.pipeline;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.hbloandeal.bo.loan.PipelineName;
import cn.caijiajia.hbloandeal.bo.loan.PreLoanBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.domain.CreditPipelineTask;
import cn.caijiajia.hbloandeal.domain.CreditPipelineTaskExample;
import cn.caijiajia.hbloandeal.mapper.CreditPipelineTaskMapper;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.PipelineTask;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;

/**
 * @author shehong
 * @date 2019/6/19
 */
@Service
@Slf4j
public class PipelineService {

    @Autowired
    private CreditPipelineTaskMapper creditPipelineTaskMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private Executor taskExecutor;

    @Autowired
    private DistributedLock distributedLock;

    @Resource(name = "primaryTxManager")
    private DataSourceTransactionManager txManager;

    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;

    public void retryTask() {
        long start=System.currentTimeMillis();
        Integer syncTransMaxNo = configs.getPipelineRetryMax();

        log.debug("retryTask start ...");

        int count = 0;
        ConcurrentLinkedQueue<CreditPipelineTask> queue = new ConcurrentLinkedQueue<>();
        for (PipelineName pipelineName : PipelineName.values()) {
            List<CreditPipelineTask> tasks = creditPipelineTaskMapper.getRetryTasks(pipelineName.toString(), syncTransMaxNo);
            if (CollectionUtils.isNotEmpty(tasks)) {
                log.debug("pipeline name is {}, last serial id is {}", pipelineName, tasks.get(tasks.size() - 1).getSerial());

                queue.addAll(tasks);
                count += tasks.size();
            }
        }
        log.debug("retryTask pipelines.size:"+count);
        multipleThreadDeal(queue, count);
        log.debug("retryTask pipeline job 耗时:"+(System.currentTimeMillis()-start));
    }

    private void multipleThreadDeal(ConcurrentLinkedQueue<CreditPipelineTask> queue, int count) {
        if (count < 1) {
            return;
        }

        //主线程继续运行标记
        int threadNum = LPUtils.nvl(configs.getPipelineThreadNum(),100);
        CountDownLatch latch = new CountDownLatch(threadNum);

        //开线程
        for (int i = 0; i < threadNum; i++) {
            taskExecutor.execute(new PipelineWorker(latch, queue));
        }
        //包装运行时异常
        try {
            latch.await();
        } catch (InterruptedException e) {
            throw new CjjClientException(ErrorResponseConstants.JOB_INTERUPPED_CODE,
                    ErrorResponseConstants.JOB_INTERRUPTED_MESSAGE, e);
        }
    }

    public final class PipelineWorker implements Runnable {
        private CountDownLatch latch;

        private ConcurrentLinkedQueue<CreditPipelineTask> queue;

        PipelineWorker(CountDownLatch latch, ConcurrentLinkedQueue<CreditPipelineTask> queue) {
            this.latch = latch;
            this.queue = queue;
        }

        @Override
        public void run() {
            CreditPipelineTask creditPipelineTask = null;
            try {
                while ((creditPipelineTask = queue.poll()) != null) {
                    DefaultTransactionDefinition def = new DefaultTransactionDefinition();
                    def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                    TransactionStatus status = txManager.getTransaction(def);
                    try {
                        distributedLock.lock("LOAN:PRODUCT:CreditPipeline:" + creditPipelineTask.getSerial());
                        List<String> pausedStatuses = Lists.newArrayList(PipelineExecStatus.INIT.toString(), PipelineExecStatus.PAUSED.toString());
                        if (pausedStatuses.contains(creditPipelineTask.getExecStatus())) {
                            PipelineTask restoredTask = pipelineTaskFactory.restoreTaskFromDatabase(creditPipelineTask.getSerial());
                            restoredTask.run();
                        }
                        txManager.commit(status);
                    } catch (Exception ex) {
                        if (!(ex instanceof HttpClientException)) {
                            log.error("同步放款状态异常", ex);
                        }
                        txManager.rollback(status);
                    } finally {
                        distributedLock.unlock("LOAN:PRODUCT:CreditPipeline:" + creditPipelineTask.getSerial());
                    }
                }
            } catch (Exception e) {
                log.error("syncLend出错" + (creditPipelineTask != null ? JSONObject.toJSONString(creditPipelineTask) : ""), e);
            } finally {
                latch.countDown();
            }
        }
    }


    public void saveLockSerial(String lockSerial, String serial) {
        CreditPipelineTask updateTask = new CreditPipelineTask();
        updateTask.setLockSerial(lockSerial);
        CreditPipelineTaskExample example = new CreditPipelineTaskExample();
        example.createCriteria().andSerialEqualTo(serial);
        creditPipelineTaskMapper.updateByExampleSelective(updateTask, example);
    }

    public void saveTaskUid(String uid, String serial) {
        CreditPipelineTask updateTask = new CreditPipelineTask();
        updateTask.setUid(uid);
        CreditPipelineTaskExample example = new CreditPipelineTaskExample();
        example.createCriteria().andSerialEqualTo(serial);
        creditPipelineTaskMapper.updateByExampleSelective(updateTask, example);
    }


    public void insertPipelineTaskAndRun(PreLoanBo preLoanBo, PipelineName name, AbstractPipelineProcess process) {
        PipelineTask pipelineTask = pipelineTaskFactory.newPipelineTask(preLoanBo.getSerial(), name.toString(), process, preLoanBo);
        saveTaskUid(preLoanBo.getUid(), preLoanBo.getSerial());
        saveLockSerial(preLoanBo.getSerial(), preLoanBo.getSerial());
        pipelineTask.run();
    }

}
