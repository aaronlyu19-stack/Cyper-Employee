package cn.caijiajia.fundcore.service.fundcore.refund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;

/**
 * 退货处理
 */
public interface RefundService {

    public void refund(IncomeNotify incomeNotify);
}
