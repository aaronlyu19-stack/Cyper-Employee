package cn.caijiajia.accountingoperation.job.repayreverse;

import cn.caijiajia.accountingoperation.bizflow.BizFlowExeService;
import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.exeception.BizFlowExecutionException;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.schedulerplus.client.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;


/**
 * 重试补偿任务
 *
 * @author wangtaotao
 * @date 2020/11/25
 */
@JobInfo(jobName = "accountingOperationBizFlowShardingRestoreJob")
@Slf4j
public class AccountingOperationBizFlowShardingRestoreJob extends JobExecutor {

    @Autowired
    private BizFlowClient bizFlowClient;

    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    @Autowired
    @Qualifier("bizflowThreadPoolExecutor")
    private ThreadPoolTaskExecutor bizflowThreadPoolExecutor;
    @Autowired
    private BizFlowExeService bizFlowExeService;

    @Override
    public JobResult execute(String externalData) {
        ShardingContext shardingContext = ShardingContext.builder().shardingTotal(1).shardingItem(0).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        int shardingTotal = shardingContext.getShardingTotal();
        int shardingItem = shardingContext.getShardingItem();
        int batCount = 100;
        int atInitTimes = -1;
        if (StringUtils.isNotBlank(externalData)) {
            String[] externalDatas = externalData.split(",");
            batCount = Integer.valueOf(externalDatas[0]);
            atInitTimes = Integer.valueOf(externalDatas[1]);
        }
        List<BfFlowInfo> list = new ArrayList<>();

        //状态为PAUSED&下次处理时间是当前时间之前的
        list.addAll(bizFlowEngineService.findBizFlowRestorePaused(batCount, shardingTotal, shardingItem));
        //状态为INIT&创建时间是n分钟之前的）
        if (atInitTimes > 0) {
            list.addAll(bizFlowEngineService.findBizFlowRestoreInit(batCount, atInitTimes, shardingTotal, shardingItem));
        }

        try {
            List<BfFlowInfo> successList = new ArrayList<>();
            CountDownLatch latch = new CountDownLatch(list.size());
            for (BfFlowInfo info : list) {
                try {
                    bizflowThreadPoolExecutor.execute(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                resetRequestId(info.getBizSerial());
                                BizflowResp bizflowResp = bizFlowClient.
                                        restoreBizFlowAndRun(info.getBizKey(), info.getBizSerial());
                                if (bizflowResp.getResult() == BizFlowStatus.SUCCESS) {
                                    successList.add(info);
                                }
                                bizFlowExeService.dealBizFlowResp(bizflowResp);
                            } catch (BizFlowExecutionException e) {
                                log.info("业务流重试任务：重试异常，业务流水号：{}, {}", info.getBizSerial(), e.getMessage(), e);
                            } finally {
                                latch.countDown();
                            }
                        }
                    });
                } catch (TaskRejectedException e) {
                    log.warn("业务流重试任务: 线程池满bizflowThreadPoolExecutor", e);
                    latch.countDown();
                }
            }
            latch.await(60, TimeUnit.MINUTES);
            log.info("业务流重试任务：总分片{}, 当前分片{}，处理数量{}，成功数量{}", shardingTotal, shardingItem, list.size(), successList.size());
        } catch (Exception e) {
            log.warn("业务流重试任务: 执行异常，需等待下一次重试", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 重置RequestId
     *
     * @param requestIdPrefix
     */
    private void resetRequestId(String requestIdPrefix) {
        String requestId = requestIdPrefix + ".BF." + UUID.randomUUID().toString().substring(0, 7);
        ParameterThreadLocal.setRequestId(requestId);
    }


}
