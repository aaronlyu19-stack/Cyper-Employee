package cn.caijiajia.fundcore.job.esign.common;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.ContractSignLogExample;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.ContractUploadFenAndTransferService;
import com.google.common.collect.Queues;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 协议回灌处理
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 4:08 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class EsignRechargeSignHandler {

    @Autowired
    private ContractUploadFenAndTransferService contractUploadFenAndTransferService;
    @Autowired
    private ContractSignLogAsyncHandler contractSignLogAsyncService;
    @Autowired
    private ContractSignLogService contractSignLogService;

    private final int THREAD_NUM = 20;

    private static final Integer NUM_PER_PAGE = 200;

    public void handle(Date startDt, boolean checkOrders) {
        // 是否插入记录
        insertContractSignLog(startDt, checkOrders);
        // 回灌协议
        rechargeEsign();
    }

    /**
     * 回灌协议
     */
    public void rechargeEsign() {
        // 执行文件回灌日志
        ContractSignLogExample queryExample = new ContractSignLogExample();
        queryExample.createCriteria()
                .andContractStatusEqualTo(ESignStateEnum.INIT.name());
        List<ContractSignLog> contractSignLogs = contractSignLogService.selectByContractStatus(ESignStateEnum.INIT.name());
        Queue<ContractSignLog> signQueue = Queues.newConcurrentLinkedQueue(contractSignLogs);
        for (int i = 0; i < THREAD_NUM; i++) {
            contractSignLogAsyncService.transferRecharge(signQueue, DbKeyThreadlocalStore.getBankThreadLocal());
        }
    }

    /**
     * 插入指定日期的协议回灌内容
     *
     * @param startDt
     * @param checkOrders
     */
    public void insertContractSignLog(Date startDt, boolean checkOrders) {
        if (checkOrders) {
            String bank = DbKeyThreadlocalStore.getBankThreadLocal();
            Queue<String> queue = new ConcurrentLinkedQueue<>();
            int beginPage = 1;
            boolean hasRemainOrderToDeal = true;
            while (hasRemainOrderToDeal) {
                Tuple<Boolean, List<String>> genInfos = contractUploadFenAndTransferService.getGenInfos(null, startDt, beginPage++, NUM_PER_PAGE);
                List<String> ordersToDeal = genInfos.getRight();
                // 过滤未插入数据库的回灌订单并添加到队列
                if (!CollectionUtils.isEmpty(ordersToDeal)) {
                    queue.addAll(ordersToDeal);
                }
                hasRemainOrderToDeal = !genInfos.getLeft();
            }
            CountDownLatch countDownLatch = new CountDownLatch(THREAD_NUM);
            for (int i = 0; i < THREAD_NUM; i++) {
                contractSignLogAsyncService.batchInsert(countDownLatch, bank, bank, queue);
            }
            awaitLatchCountToZero(countDownLatch);
        }
    }

    /**
     * 等待线程执行完成
     *
     * @param countDownLatch
     */
    private static void awaitLatchCountToZero(CountDownLatch countDownLatch) {
        try {
            countDownLatch.await(10, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CjjServerException(10000, "线程中断", e);
        }
    }
}
