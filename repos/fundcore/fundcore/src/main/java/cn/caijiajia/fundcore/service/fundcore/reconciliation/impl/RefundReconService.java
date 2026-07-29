package cn.caijiajia.fundcore.service.fundcore.reconciliation.impl;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.ReconConstants;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.IReconciliationService;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * 退单对账
 */
@Slf4j
public abstract class RefundReconService implements IReconciliationService {

    private static final Integer THREAD_NUM = 5;

    @Autowired
    private Executor taskExecutor;

    @Autowired
    protected DataSourceTransactionManager txManager;

    @Autowired
    private ClearingConfigs clearingConfigs;

    @Autowired
    protected ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    /**
     * 获取文件
     *
     * @param dateStr
     * @return
     */
    public abstract String findReconFile(String dateStr, String type);

    /**
     * 解析文件
     * 因为文件入库，JSONObject需要有ReconConstants的TRANS_AMT，TRANS_DATE，TRANS_STATUS，TRANS_ID，RECON_TYPE，ORIGIN_DATA字段
     *
     * @param fileStr
     * @return
     */
    public abstract List<JSONObject> parseFile(String fileStr, String type);

    @Override
    public void begin(Date orderDate, String type) {

        //1.获取文件
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(orderDate);
        String fileStr = findReconFile(dateStr, type);
        if (fileStr != null) {
            //2.解析文件
            List<JSONObject> list = parseFile(fileStr, type);
            log.info("退单文件解析完成");
            //3.对账
            reconciliation(list, orderDate);
        } else {
            log.warn("退单文件对账失败,文件不存在!");
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    protected void dealRefund(Map<String, Object> map, ReconCounts reconCounts, Date orderDate){
        return;
    }

    /**
     * 对账
     *
     * @param list
     * @return
     */
    protected void reconciliation(List<JSONObject> list, Date orderDate) {
        ReconCounts reconCounts = new ReconCounts();

        ConcurrentLinkedQueue<JSONObject> queue = new ConcurrentLinkedQueue<>();
        queue.addAll(list);

        CountDownLatch countDownLatch = new CountDownLatch(THREAD_NUM);

        // 在每个线程中添加线程变量，以确保查找正确的数据源
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        for (int i = 0; i < THREAD_NUM; i++) {
            taskExecutor.execute(new BatchThread(queue, reconCounts, orderDate, countDownLatch, bank));
        }

        awaitLatchCountToZero(countDownLatch);
    }

    private static void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(10000, "线程中断", e);
        }
    }

    class BatchThread implements Runnable {
        private ConcurrentLinkedQueue<JSONObject> queue;
        private ReconCounts reconCounts;
        private Date orderDate;
        private CountDownLatch countDownLatch;
        private String bank;

        BatchThread(ConcurrentLinkedQueue<JSONObject> queue, ReconCounts reconCounts, Date orderDate, CountDownLatch countDownLatch, String bank) {
            this.queue = queue;
            this.reconCounts = reconCounts;
            this.orderDate = orderDate;
            this.countDownLatch = countDownLatch;
            this.bank = bank;
        }

        @Override
        public void run() {
            log.info(bank + "开始接收退单对账消息");
            JSONObject object = null;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((object = queue.poll()) != null) {
                    Map<String, Object> map = Maps.newHashMap();
                    map.put(ReconConstants.BANK_DATA, object);
                    map.put(ReconConstants.RECON_TYPE, object.getString(ReconConstants.RECON_TYPE));
                    //处理退单对账逻辑
                    dealRefund(map,reconCounts,orderDate);
                    continue;
                }
            } catch (Exception e) {
                log.warn("退单对账出错，请求数据{}，资方{}", JSONObject.toJSONString(object), DbKeyThreadlocalStore.getBankThreadLocal(),e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }
    }
}
