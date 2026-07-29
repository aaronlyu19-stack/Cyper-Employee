package cn.caijiajia.fundcore.job.sync;

import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.sync.CommonSyncRepayExceedTimeAlertService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * used to trigger an alarm about which order exceed time are sync to fund
 */

@Slf4j
@JobInfo
public class CommonSyncRepayExceedTimeAlertJob extends FundcoreJobExecutor{

    @Autowired
    private CommonSyncRepayExceedTimeAlertService commonSyncRepayExceedTimeAlertService;

    @Override
    protected void executeInternal(String externalData) {
        try {
            if (!commonSyncRepayExceedTimeAlertService.inSpecificDarkPeriod("repay")) {
                boolean existUnSyncOrder = commonSyncRepayExceedTimeAlertService.existUnSyncRepayOrder();
                if (existUnSyncOrder) {
                    log.warn("bank:{},存在未同步还款信息的订单分期", DbKeyThreadlocalStore.getBankThreadLocal());
                    throw CommonExceptionFactory.systemException;
                }
                boolean existUnRebuyOrder = commonSyncRepayExceedTimeAlertService.existUnRebuyOrder();
                if (existUnRebuyOrder) {
                    log.warn("bank:{},存在未回购成功的订单", DbKeyThreadlocalStore.getBankThreadLocal());
                    throw CommonExceptionFactory.systemException;
                }
            }
        } catch (Exception ex) {
            log.warn("同步还款异常", ex);
            if (DateTime.now().getHourOfDay() < 21) {
                throw CommonExceptionFactory.systemException;
            }
        }
    }
}
