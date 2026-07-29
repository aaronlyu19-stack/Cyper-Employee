package cn.caijiajia.hbloandeal.service.repay.builder;

import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import cn.caijiajia.hbloandeal.component.task.BaseTask;

/**
 * @author Terry
 * @date 2019/11/8
 */
public abstract class BasePendingRepayBuilderTask extends BaseTask<PendingRepayInfoResp.PendingRepayment> {
    private PendingRepayBuildService pendingRepayBuildService;
    private PendingRepayBuildParams pendingRepayBuildParams;

    public BasePendingRepayBuilderTask(PendingRepayBuildService pendingRepayBuildService, PendingRepayBuildParams pendingRepayBuildParams) {
        this.pendingRepayBuildService = pendingRepayBuildService;
        this.pendingRepayBuildParams = pendingRepayBuildParams;
    }

    @Override
    protected PendingRepayInfoResp.PendingRepayment calculate() {
        return buildPendingRepayment(pendingRepayBuildService, pendingRepayBuildParams);
    }

    /**
     * 组装待还信息
     *
     * @param pendingRepayBuildService
     * @param pendingRepayBuildParams
     * @return
     */
    protected abstract PendingRepayInfoResp.PendingRepayment buildPendingRepayment(PendingRepayBuildService pendingRepayBuildService, PendingRepayBuildParams pendingRepayBuildParams);
}
