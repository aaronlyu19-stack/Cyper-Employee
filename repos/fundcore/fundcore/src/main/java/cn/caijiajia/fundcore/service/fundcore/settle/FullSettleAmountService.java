package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;

/**
 * 完全控制settleAmount标志的接口 这个不会填充默认实现
 * 该实现以方法为维度
 */
public interface FullSettleAmountService extends SettleAmountService {

    @Override
    default FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {
        return null;
    }
}
