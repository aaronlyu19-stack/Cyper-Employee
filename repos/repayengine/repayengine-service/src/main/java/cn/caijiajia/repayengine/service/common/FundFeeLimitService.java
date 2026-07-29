package cn.caijiajia.repayengine.service.common;

import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;

public interface FundFeeLimitService {

    void refreshFundFeeLimit4StageOrder(StageOrderWrapper stageOrderWrapper);
}
