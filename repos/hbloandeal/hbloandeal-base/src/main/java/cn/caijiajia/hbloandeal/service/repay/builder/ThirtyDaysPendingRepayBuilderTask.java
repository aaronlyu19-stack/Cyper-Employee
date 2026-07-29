package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;

/**
 * Created by Terry on 2019/11/8.
 */
public class ThirtyDaysPendingRepayBuilderTask extends BasePendingRepayBuilderTask {
    public ThirtyDaysPendingRepayBuilderTask(PendingRepayBuildService pendingRepayBuildService, PendingRepayBuildParams pendingRepayBuildParams) {
        super(pendingRepayBuildService, pendingRepayBuildParams);
    }

    @Override
    protected PendingRepayInfoResp.PendingRepayment buildPendingRepayment(PendingRepayBuildService pendingRepayBuildService, PendingRepayBuildParams pendingRepayBuildParams) {
        return pendingRepayBuildService.buildThirtyPendingRepayment(pendingRepayBuildParams);
    }
}
