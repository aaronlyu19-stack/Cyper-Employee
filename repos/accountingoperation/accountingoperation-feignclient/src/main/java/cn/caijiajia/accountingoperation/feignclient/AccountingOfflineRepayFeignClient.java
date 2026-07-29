package cn.caijiajia.accountingoperation.feignclient;

import cn.caijiajia.accountingoperation.common.req.FraudOrderQueryReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.GetPlanIncomeInfoReq;
import cn.caijiajia.accountingoperation.common.resp.FraudOrderQueryResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.GetPlanIncomeInfoResp;
import cn.caijiajia.repayengine.common.req.PreRepayReq;
import cn.caijiajia.repayengine.common.req.QueryRepayResultReq;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.resp.PreRepayResult;
import cn.caijiajia.repayengine.common.resp.RepayResult;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "accountingoperation", path = "/accountingoperation")
public interface AccountingOfflineRepayFeignClient {

    @PostMapping("/offline/repay/preRepay")
    PreRepayResult preRepay(PreRepayReq req);

    @PostMapping("/offline/repay/doRepay")
    RepayResult repay(RepayReq req);

    @PostMapping("/offline/repay/queryRepayResult")
    RepayResult queryRepayReault(QueryRepayResultReq req);

    @ApiOperation("台账获取线下还款的挂帐和分期的入账信息")
    @PostMapping("/offlineRepay/getPlanIncomeInfo")
    GetPlanIncomeInfoResp getPlanIncomeInfo(@RequestBody GetPlanIncomeInfoReq planIncomeInfoReq);

    @PostMapping("/getFraudOrder")
    FraudOrderQueryResp getFraudOrder(@RequestBody FraudOrderQueryReq req);
}
