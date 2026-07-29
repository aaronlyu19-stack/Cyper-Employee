package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.accountingoperation.feignclient.AccountingOfflineRepayFeignClient;
import cn.caijiajia.repayengine.common.req.PreRepayReq;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.PreRepayResult;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * accountingoperation 调用
 */
@Service
public class AccountingOperationClient {

    @Autowired
    private AccountingOfflineRepayFeignClient accountingOfflineRepayFeignClient;

    public PreRepayResult preRepay(PreRepayReq req){
        return accountingOfflineRepayFeignClient.preRepay(req);
    }

    /**
     * 线下还款执行扣款
     *
     * @param repayReq req
     **/
    public RepayResult repay(RepayReq repayReq){
        return accountingOfflineRepayFeignClient.repay(repayReq);
    }


    /**
     * 线下还款查询扣款结果
     *
     * @param queryRepayResultReq req
     **/
    public RepayResult queryRepayReault(QueryRepayResultReq queryRepayResultReq){
        return accountingOfflineRepayFeignClient.queryRepayReault(queryRepayResultReq);
    }
}
