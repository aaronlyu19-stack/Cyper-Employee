package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.req.LendIncomeReq;
import cn.caijiajia.loancore.common.req.LendTrialReq;
import cn.caijiajia.loancore.common.resp.LendIncomeResp;
import cn.caijiajia.loancore.common.resp.LendTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 借款
 *
 * @author wangtaotao
 */
@FeignClient(name = "xdloancore")
public interface LendClient {

    /**
     * 借款试算
     *
     * @param req req
     * @return LendTrialResp
     */
    @RequestMapping(value = "/xdloancore/lend/trial", method = RequestMethod.POST)
    LendTrialResp lendTrial(@RequestBody LendTrialReq req);

    /**
     * 借款入账
     *
     * @param req req
     * @return LendIncomeResp
     */
    @RequestMapping(value = "/xdloancore/lend/income", method = RequestMethod.POST)
    LendIncomeResp lendIncome(@RequestBody LendIncomeReq req);
}
