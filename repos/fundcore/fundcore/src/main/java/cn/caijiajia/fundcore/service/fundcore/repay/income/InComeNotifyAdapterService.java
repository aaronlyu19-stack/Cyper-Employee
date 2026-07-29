package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.enums.StatusEnum;

/**
 * @author zengxiaojie
 */
public interface InComeNotifyAdapterService {

    /**
     * 入账通知业务流拉起来之前
     *
     * @param incomeNotify
     */
    void incomeNotifyRunBizFlowBefore(IncomeNotify incomeNotify, StatusEnum status);

}
