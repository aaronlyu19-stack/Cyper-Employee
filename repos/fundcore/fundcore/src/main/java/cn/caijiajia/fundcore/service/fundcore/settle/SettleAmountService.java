package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;

public interface SettleAmountService {
    FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq);
}
