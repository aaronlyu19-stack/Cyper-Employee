package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.Future;

/**
 * @author Terry
 * @date 2019/11/8
 */
@Service
public class ConcurrentPendingRepayBuildService {
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private PendingRepayBuildService pendingRepayBuildService;

    public PendingRepayGroupInfo buildPendingRepayGroup(PendingRepayBuildParams params) {
        try {
            ThirtyDaysPendingRepayBuilderTask thirtyDaysPendingRepayBuilderTask = new ThirtyDaysPendingRepayBuilderTask(pendingRepayBuildService, params);
            TotalPendingRepayBuilderTask totalPendingRepayBuilderTask = new TotalPendingRepayBuilderTask(pendingRepayBuildService, params);
            Future<PendingRepayInfoResp.PendingRepayment> thirtyDaysPendingRepayFuture = taskExecutor.submit(thirtyDaysPendingRepayBuilderTask);
            Future<PendingRepayInfoResp.PendingRepayment> totalDaysPendingRepayFuture = taskExecutor.submit(totalPendingRepayBuilderTask);

            return PendingRepayGroupInfo.builder()
                    .thirtyDaysRepayInfo(thirtyDaysPendingRepayFuture.get())
                    .totalRepayInfo(totalDaysPendingRepayFuture.get())
                    .build();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }
    }
}