package cn.caijiajia.payment.service.repository.servicefeesynclog;

/**
 * @author wuxiaoxing
 * @date 2019-08-08 17:05
 */
public interface IServiceFeeSyncLogRepository {
    ServiceFeeSyncLog getTodayLastLog();

    void insertServiceFeeSyncLog(ServiceFeeSyncLog serviceFeeSyncLog);
}
