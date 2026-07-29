package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;

/**
 * 更新还款计划/二清
 * @author lv
 */
public interface FundStandNotifyUpdateService {

    /**
     * 更新还款计划/二清
     * @param notifyResult
     * @param stageOrder
     */
    boolean handleStagePlanAndPayPlan(NotifyResultBo notifyResult, StageOrder stageOrder);

}
