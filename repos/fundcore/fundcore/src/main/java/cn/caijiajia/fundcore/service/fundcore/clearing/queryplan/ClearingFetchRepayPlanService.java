package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingSupportBank;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款计划by资方配置
 **/
public interface ClearingFetchRepayPlanService extends ClearingSupportBank {

    /**
     * 二清 获取资方资信还款计划
     * @param context
     * @return
     */
    RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context);

}
