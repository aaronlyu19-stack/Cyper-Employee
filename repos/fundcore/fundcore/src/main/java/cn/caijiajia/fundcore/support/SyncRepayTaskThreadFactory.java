package cn.caijiajia.fundcore.support;

import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonBuyBackService;
import cn.caijiajia.fundcore.service.fundcore.batch.CommonSyncRepayService;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * used to handle sync repay task asynchronously
 */
@Slf4j
@Component
public class SyncRepayTaskThreadFactory {

    @Autowired
    private List<CommonBuyBackService> commonBuyBackServiceList;

    @Autowired
    private List<CommonSyncRepayService> commonSyncRepayServiceList;

    @Qualifier(value = "syncRepayExecutor")
    @Autowired
    private ThreadPoolTaskExecutor syncRepayExecutor;


    /**
     * used to handle sync repay task asynchronously
     * if buyback is true, handle buyback task, otherwise, handle sync repay task
     * @param buyback
     * @param orderNo
     */
    public void handleSyncRepayTask(boolean buyback, String orderNo, String bank) {
        log.info("开始执行同步任务,订单号：{}", orderNo);
        syncRepayExecutor.execute(new SyncRepayTask(buyback, orderNo, bank));
    }

    private void beginHandleSyncRepayTask(boolean buyback, String orderNo, String bank) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            if (buyback) {
                CommonBuyBackService concreteBuyBackService = ServiceSupportUtils.getAnalysisService(commonBuyBackServiceList, BankEnum.valueOf(bank));
                concreteBuyBackService.handleTaskByOrderNo(orderNo);
            } else {
                CommonSyncRepayService concreteSyncRepayService = ServiceSupportUtils.getAnalysisService(commonSyncRepayServiceList, BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()));
                concreteSyncRepayService.handleTaskByOrderNo(orderNo);
            }
        } catch (Exception ex) {
            log.warn("执行同步任务失败，订单号：{}", orderNo);
            throw ex;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }

    class SyncRepayTask implements Runnable {
        private boolean buyback;
        private String orderNo;
        private String bank;

        public SyncRepayTask(boolean buyback, String orderNo, String bank) {
            this.buyback = buyback;
            this.orderNo = orderNo;
            this.bank = bank;
        }

        public String getOrderNo() {
            return this.orderNo;
        }

        public boolean isBuyback() {
            return buyback;
        }

        public String getBank() {
            return this.bank;
        }

        @Override
        public void run() {
            beginHandleSyncRepayTask(buyback, orderNo, bank);
        }
    }
}
