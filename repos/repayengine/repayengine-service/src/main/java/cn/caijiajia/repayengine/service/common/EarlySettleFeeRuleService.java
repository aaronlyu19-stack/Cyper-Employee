package cn.caijiajia.repayengine.service.common;

import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;

public interface EarlySettleFeeRuleService {

    void refreshEarlySettleFeeConfig4StageOrder(StageOrderWrapper stageOrderWrapper);
}
