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
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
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
 * Created by jianghaibo on 16/11/17.
 */
@Slf4j
public abstract class BankDockingReconService implements IReconciliationService {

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
            log.info("文件解析完成");
            //3.对账
            reconciliation(list, orderDate);
        } else {
            log.warn("对账失败,文件不存在!");
            throw new CjjClientException(ErrorResponse.FILE_GET_ERR_CODE, ErrorResponse.FILE_GET_ERR_MSG);
        }
    }

    /**
     * 还呗掉单
     *
     * @param map
     * @param reconCounts
     * @return
     */
    public abstract boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts);

    /**
     * 存储差异
     *
     * @param map
     * @param orderDate
     */
    public abstract void saveDif2DB(Map<String, Object> map, Date orderDate);

    /**
     * 比较还呗和银行记录
     *
     * @param map
     * @param reconCounts
     * @return
     */
    public abstract boolean compare(Map<String, Object> map, ReconCounts reconCounts);

    /**
     * 更新对账状态
     *
     * @param map
     */
    public abstract void updateReconStatus(Map<String, Object> map);

    /**
     * 处理银行掉单
     *
     * @param reconCounts
     * @param orderDate
     */
    public abstract void bankDropped(ReconCounts reconCounts, Date orderDate);

    /**
     * 统计对账结果
     *
     * @param reconCounts
     * @param orderDate
     */
    public abstract void summaryRecon(ReconCounts reconCounts, Date orderDate);

    /**
     * 不再区分资方-废弃
     *
     * @return
     */
    protected BankEnum getBank() {
        return null;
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

        bankDropped(reconCounts, orderDate);
        summaryRecon(reconCounts, orderDate);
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
            log.info(bank + "开始接收对账消息");
            JSONObject object = null;
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                while ((object = queue.poll()) != null) {
                    Map<String, Object> map = Maps.newHashMap();
                    map.put(ReconConstants.BANK_DATA, object);
                    map.put(ReconConstants.RECON_TYPE, object.getString(ReconConstants.RECON_TYPE));
                    boolean isHbDropped = isHbDropped(map, reconCounts);
                    droppedAfter(map,reconCounts);
                    if (isHbDropped) {
                        //还呗掉单且资方为成功
                        if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                            saveDif2DB(map, orderDate);
                        }
                        continue;
                    }
                    //还呗未掉单
                    if (compare(map, reconCounts)) {
                        //对账成功，更新状态
                        updateReconStatus(map);
                        continue;
                    }
                    //有差异，记录差异到数据库
                    saveDif2DB(map, orderDate);
                    continue;
                }
            } catch (Exception e) {
                log.warn("对账出错，请求数据{}，资方{}", JSONObject.toJSONString(object), DbKeyThreadlocalStore.getBankThreadLocal(), e);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                countDownLatch.countDown();
            }
        }
    }

    protected void droppedAfter(Map<String, Object> map, ReconCounts reconCounts) {
        return;

    }

    protected boolean ifClearing() {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        return  clearingConfigs.getClearingBank().contains(bank);
    }

    protected boolean ifAccum(){
        return false;
    }

    protected boolean ifValidSingle(){
        return true;
    }

    protected Date convertTime(Date date, String flag) {
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(date);
        if ("end".equals(flag)) {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 23, 59, 59);
        } else {
            gc.set(gc.get(Calendar.YEAR), gc.get(Calendar.MONTH), gc.get(Calendar.DATE), 0, 0, 0);
        }

        return gc.getTime();
    }
}
