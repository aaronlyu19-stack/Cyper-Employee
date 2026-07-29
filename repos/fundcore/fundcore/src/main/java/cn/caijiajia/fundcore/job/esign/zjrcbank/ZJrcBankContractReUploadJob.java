package cn.caijiajia.fundcore.job.esign.zjrcbank;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.ThreadPoolTaskExecutorConfig;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author liuhai
 * @Date : 2023/4/11
 */
@Slf4j
@JobInfo(jobName = "zJrcBankContractReUploadJob")
public class ZJrcBankContractReUploadJob extends JobExecutor {
    private static final Integer THREAD_NUM = 5;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;

    @Resource(name = ThreadPoolTaskExecutorConfig.UPLOAD_TASK_EXECUTOR)
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    private static final Map<String, String> contractTypeMap;


    static {
        contractTypeMap = new HashMap<>();
        contractTypeMap.put("ZJRCBANK", "zjnsyh_wtdbht");
        contractTypeMap.put("ZJRCBANK_ZHX_FDB", "zjnsyh_wtdbht");
        contractTypeMap.put("ZJRCBANK_ZSPH", "ZJRCBANK.wtdbhtzsph");
        contractTypeMap.put("ZJRCBANK_XAHF", "ZJRCBANK.wtdbhtxahf");
    }

    @Override
    public JobResult execute(String json) {
        try {
            List<StageOrder> stageOrderList = new ArrayList<>();
            ContractReUploadDto reUploadDto = JSONObject.toJavaObject(JSONObject.parseObject(json), ContractReUploadDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(reUploadDto.getBank());
            switch (reUploadDto.getModel()) {
                case "1":
                    Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getStartDate());
                    Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getEndDate());
                    stageOrderList = stageOrderService.querySuccessStageOrderByScope(startDate, endDate);
                    break;
                case "2":
                    Date reallyDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getReallyDate());
                    stageOrderList = stageOrderService.querySuccessStageOrder(reallyDate);
                    break;
                case "3":
                    stageOrderList = stageOrderService.queryOrders(reUploadDto.getStageOrderNoList());
                    break;
            }
            if (stageOrderList == null || stageOrderList.size() == 0) {
                throw new RuntimeException("上传对应订单查询有误,请核实!");
            }
            int totalCount = stageOrderList.size();
            log.info("紫金该批次补传订单条数为" + totalCount);
            AtomicInteger atomicIntegerSuccess = new AtomicInteger(0);
            AtomicInteger atomicIntegerFailed = new AtomicInteger(0);
            List<String> synchronizedList = Collections.synchronizedList(new ArrayList<>());

            ConcurrentLinkedQueue<StageOrder> queue = new ConcurrentLinkedQueue<>();
            queue.addAll(stageOrderList);
            CountDownLatch countDownLatch = new CountDownLatch(THREAD_NUM);
//            stageOrderList.forEach(e -> runTask(e, atomicIntegerSuccess, atomicIntegerFailed, synchronizedList));
            for (int i = 0; i < THREAD_NUM; i++) {
                runTask(queue, countDownLatch, atomicIntegerSuccess, atomicIntegerFailed, synchronizedList,reUploadDto.getBank());
            }
            awaitLatchCountToZero(countDownLatch);
            log.info("紫金本次批次" + reUploadDto.getBatchNo() + "处理订单总数量为" + totalCount + ",其中成功数量为:" + atomicIntegerSuccess.get() + ",失败数量为:" + atomicIntegerFailed.get());
            if (synchronizedList != null && synchronizedList.size() > 0) {
                log.info("失败订单号打印为" + synchronizedList);
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("紫金合同文件上传异常" + e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public void runTask(ConcurrentLinkedQueue<StageOrder> queue, CountDownLatch countDownLatch, AtomicInteger atomicIntegerSuccess, AtomicInteger atomicIntegerFailed, List<String> synchronizedList,String bank) {
        try {
            threadPoolTaskExecutor.execute(new TaskThread(queue, countDownLatch, atomicIntegerSuccess, atomicIntegerFailed, synchronizedList,bank));
        } catch (RejectedExecutionException e) {
            log.warn("线程池满了:" + queue.poll(), e);
        } catch (Exception ex) {
            log.warn("执行线程失败:" + queue.poll(), ex);
        }
    }

    private class TaskThread implements Runnable {
        private ConcurrentLinkedQueue<StageOrder> queue;
        private CountDownLatch countDownLatch;
        private AtomicInteger atomicIntegerSuccess;
        private AtomicInteger atomicIntegerFailed;
        private List<String> synchronizedList;
        private String bank;

        TaskThread(ConcurrentLinkedQueue<StageOrder> queue, CountDownLatch countDownLatch, AtomicInteger atomicIntegerSuccess, AtomicInteger atomicIntegerFailed, List<String> synchronizedList,String bank) {
            this.queue = queue;
            this.countDownLatch = countDownLatch;
            this.atomicIntegerSuccess = atomicIntegerSuccess;
            this.atomicIntegerFailed = atomicIntegerFailed;
            this.synchronizedList = synchronizedList;
            this.bank=bank;
        }

        @Override
        public void run() {
            StageOrder stageOrder;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((stageOrder = queue.poll()) != null) {
                    ContractLog contractLog = contractLogService.queryContractLog(stageOrder.getStageOrderNo(), contractTypeMap.get(stageOrder.getAssetId()));
                    if (contractLog == null || StringUtils.isEmpty(contractLog.getS3Path())) {
                        atomicIntegerFailed.getAndIncrement();
                        synchronizedList.add(stageOrder.getStageOrderNo());
                        log.info("当前订单未成功生成担保合同!");
                        continue;
                    }
                    if (StringUtils.isEmpty(stageOrder.getTransSerial())) {
                        atomicIntegerFailed.getAndIncrement();
                        synchronizedList.add(stageOrder.getStageOrderNo());
                        log.info("当前订单表放款申请号为空!");
                        continue;
                    }
                    Map<String, Object> extFiledMap = new HashMap<>();
                    extFiledMap.put("fileName", stageOrder.getTransSerial() + ".zip");
                    extFiledMap.put("zipName", stageOrder.getTransSerial() + ".zip");
                    extFiledMap.put("applyDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYY_MM_DD));
                    extFiledMap.put("applyNo", stageOrder.getTransSerial());
                    extFiledMap.put("updateType", "policy");
                    List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();
                    SubFileTransferReq subFileTransferReq = new SubFileTransferReq();
                    subFileTransferReq.setSrcFileId(contractLog.getS3Path());
                    subFileTransferReq.setS3Bucket(contractLog.getS3Bucket());
                    subFileTransferReq.setDstFileName(stageOrder.getTransSerial() + "_policy.pdf");
                    subFileTransferReqs.add(subFileTransferReq);
                    FileGwTransferResp fileGwTransferResp = fileGwTransferAdapter.transfer(FileGwTransferReq.builder().extField(extFiledMap).
                            bizSerial(UUID.randomUUID().toString()).
                            interfaceId("u.zjrcbank.credit.file").subFileTransferReqs(subFileTransferReqs).build());
                    if (fileGwTransferResp != null
                            && fileGwTransferResp.isAccept()
                            && "2000".equals(fileGwTransferResp.getCode())) {
                        atomicIntegerSuccess.getAndIncrement();
                    } else {
                        atomicIntegerFailed.getAndIncrement();
                        synchronizedList.add(stageOrder.getStageOrderNo());
                    }
                }
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }
    }

    private static void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(240, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(10000, "线程中断", e);
        }
    }
}
