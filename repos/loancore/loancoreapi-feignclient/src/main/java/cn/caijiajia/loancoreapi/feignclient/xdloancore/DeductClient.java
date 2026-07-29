package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.req.DeductReq;
import cn.caijiajia.loancore.common.req.RepayTrialReq;
import cn.caijiajia.loancore.common.resp.DeductResp;
import cn.caijiajia.loancore.common.resp.RepayTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(name = "xdloancore")
public interface DeductClient {


    /**
     * 扣款记账
     * @param req req
     * @return DeductResp
     */
    @RequestMapping(value = "/xdloancore/deduct/income", method = RequestMethod.POST)
    DeductResp deductIncome(@RequestBody DeductReq req);
}
