package cn.caijiajia.fundcore.service.fundcore.common.inter;

import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;

/**
 * Created by zhanghao on 2019/9/19.
 */
public interface ISupportBankCard {
    QuerySupportBankResp querySupportBankResp(QuerySupportBankReq querySupportBankReq);

    default boolean supportBank(String bank) {
        return false;
    }
}
