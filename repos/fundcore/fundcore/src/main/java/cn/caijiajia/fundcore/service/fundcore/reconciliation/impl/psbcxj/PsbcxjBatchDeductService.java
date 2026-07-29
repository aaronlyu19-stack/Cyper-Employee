package cn.caijiajia.fundcore.service.fundcore.reconciliation.impl.psbcxj;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.reconciliation.psbcxj.PsbcBatchFileBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.PsbcxjRepayFileSyncReService;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.parser.CommonFindReconFile;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PsbcxjBatchDeductService {
    @Autowired
    private CommonFindReconFile commonFindReconFile;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private PsbcxjRepayFileSyncReService psbcxjRepayFileSyncReService;

    @Autowired
    private Executor taskExecutor;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    public void execute(Date orderDate, String type) {
//        log.info("PsbcxjBatchDeductService orderDate {},type {}",orderDate,type);
        Integer count = existMultiFile(orderDate, type);
//        log.info("PsbcxjBatchDeductService count  {}",count);
        Integer number = 0;
        String fileName;
        while (count > 0 && number < count) {
            fileName = commonFindReconFile.assembFileName(DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD), type);
            log.info("PsbcxjBatchDeductService fileName  {},number {}", fileName, number);
            if (number > 0) {
                fileName = fileName + "_" + number.toString();
            }
            String fileStr = commonFindReconFile.downFilefromS3(fileName);
//            log.info("PsbcxjBatchDeductService fileStr  {}",fileStr);
            if (fileStr != null) {
                List<PsbcBatchFileBo> psbcBatchFileBos = commonFindReconFile.parseFileStr(fileStr, PsbcBatchFileBo.class);
//                log.info("PsbcxjBatchDeductService-psbcBatchFileBos  {}", JSONObject.toJSON(psbcBatchFileBos));
                if (CollectionUtils.isNotEmpty(psbcBatchFileBos)) {
                    Map<String, List<PsbcBatchFileBo>> collect = psbcBatchFileBos.stream().filter(psbcBatchFileBo -> StringUtils.isNotBlank(psbcBatchFileBo.getLoanaccount())).collect(Collectors.groupingBy(PsbcBatchFileBo::getLoanaccount));
//                    log.info("PsbcxjBatchDeductService-collect，{}", JSONObject.toJSON(collect));
                    List<String> loanReceiptNos = Lists.newArrayList();
                    collect.entrySet().stream().forEach(entry -> {
                        if (StringUtils.isNotBlank(entry.getKey())) {
                            loanReceiptNos.add(entry.getKey());
                        }
                    });
//                    log.info("PsbcxjBatchDeductService loanReceiptNos  {}",loanReceiptNos);
                    handleData(loanReceiptNos);
//                    log.info("PsbcxjBatchDeductService handleData  {}",loanReceiptNos);
                    //解析对账文件，同步RE
                    psbcxjRepayFileSyncReService.prepareHandleRepayFile(psbcBatchFileBos, DbKeyThreadlocalStore.getBankThreadLocal());
                }
            } else {
                log.warn("对账失败,文件不存在!");
                throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
            }
            number = number + 1;
        }
        if (count < 1) {
            log.warn("没有批扣文件");
        }
    }

    /**
     * 判断当天是否存在多个批扣文件
     *
     * @param orderDate
     * @param type
     */
    public Integer existMultiFile(Date orderDate, String type) {
        String fileName = commonFindReconFile.assembFileName(DateUtils.dateToString(orderDate, DateStyle.YYYYMMDD), type);
        Integer number = 0;
        String tempFileName = fileName;
//        log.info("PsbcxjBatchDeductService-existMultiFile fileName  {},bucketName {}",fileName,bucketName);
        while (s3Service.doesObjectExist(bucketName, tempFileName)) {
            number = number + 1;
            tempFileName = fileName + "_" + number.toString();
//            log.info("PsbcxjBatchDeductService-existMultiFile tempFileName  {}",tempFileName);
        }
        return number;
    }

    public void handleData(List<String> loanReceiptNos) {
        ConcurrentLinkedQueue<String> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(loanReceiptNos);
        CountDownLatch countDownLatch = new CountDownLatch(5);
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        for (int i = 0; i < 5; i++) {
            taskExecutor.execute(new BatchThread(queue, countDownLatch, bank));
        }
        awaitLatchCountToZero(countDownLatch);
    }

    public void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(10000, "线程中断", e);
        }
    }

    class BatchThread implements Runnable {
        private ConcurrentLinkedQueue<String> queue;
        private CountDownLatch countDownLatch;
        private String bank;

        BatchThread(ConcurrentLinkedQueue<String> queue, CountDownLatch countDownLatch, String bank) {
            this.queue = queue;
            this.countDownLatch = countDownLatch;
            this.bank = bank;
        }

        @Override
        public void run() {
            String loanReceiptNo;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((loanReceiptNo = queue.poll()) != null) {
                    StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(loanReceiptNo);
                    if (stageOrder != null) {
                        commonOrderQueryService.syncLoanStage(stageOrder, true);
                    }
                    continue;
                }
            } catch (Exception e) {
                log.warn("处理批扣文件错误", e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }
    }
}
