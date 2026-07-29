package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;

import java.util.List;

public interface ISyncPlanToLocalService {
    void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo);
}
