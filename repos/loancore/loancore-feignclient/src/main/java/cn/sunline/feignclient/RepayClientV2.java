package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.RepayIncomeRespFeign;
import cn.sunline.feignclient.model.tfc.repay.PackageRepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2ReqFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 还款入账
 */

@FeignClient(name = "loancore")
public interface RepayClientV2 {

    @Deprecated
    @ResponseBody
    @RequestMapping(value = "/loancore/tfcRepay", method = RequestMethod.POST)
    RepayIncomeRespFeign tfcRepay(@RequestBody RepayIncomeReqFeign req);

    /**
     * 还款入账
     *
     * @param req
     * @return
     */
    @Deprecated
    @ResponseBody
    @RequestMapping(value = "/loancore/repay/income", method = RequestMethod.POST)
    RepayIncomeV2RespFeign repayIncome(@RequestBody RepayIncomeV2ReqFeign req);

    /**
     * 打包还款入账
     *
     * @param req
     * @return
     */
    @Deprecated
    @ResponseBody
    @RequestMapping(value = "/loancore/package/repay/income", method = RequestMethod.POST)
    RepayIncomeV2RespFeign packageRepayIncome(@RequestBody PackageRepayIncomeReqFeign req);
}
