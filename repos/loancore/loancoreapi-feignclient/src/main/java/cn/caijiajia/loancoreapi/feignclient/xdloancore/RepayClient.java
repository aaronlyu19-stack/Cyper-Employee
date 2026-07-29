package cn.caijiajia.loancoreapi.feignclient.xdloancore;

import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.resp.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

/**
 * 还款
 *
 * @author wangtaotao
 */
@FeignClient(name = "xdloancore")
public interface RepayClient {

    /**
     * 还款试算
     *
     * @param req req
     * @return RepayTrialResp
     */
    @RequestMapping(value = "/xdloancore/repay/trial", method = RequestMethod.POST)
    RepayTrialResp repayTrial(@RequestBody RepayTrialReq req);

    /**
     * 还款申请
     *
     * @param req req
     * @return RepayApplyResp
     */
    @RequestMapping(value = "/xdloancore/repay/apply", method = RequestMethod.POST)
    RepayApplyResp repayApply(@RequestBody RepayApplyReq req);

    /**
     * 还款入账
     *
     * @param req req
     * @return RepayIncomeResp
     */
    @RequestMapping(value = "/xdloancore/repay/income", method = RequestMethod.POST)
    RepayIncomeResp repayIncome(@RequestBody RepayIncomeReq req);

    /**
     * 还款解锁
     *
     * @param req req
     * @return RepayClearResp
     */
    @RequestMapping(value = "/xdloancore/repay/clear", method = RequestMethod.POST)
    RepayClearResp repayClear(@RequestBody RepayClearReq req);

    /**
     * 还款入账明细查询
     *
     * @param req req
     * @return RepayIncomeQueryResp
     */
    @RequestMapping(value = "/xdloancore/repay/incomeQuery", method = RequestMethod.POST)
    RepayIncomeQueryResp repayIncomeQuery(@RequestBody RepayIncomeQueryReq req);
}
