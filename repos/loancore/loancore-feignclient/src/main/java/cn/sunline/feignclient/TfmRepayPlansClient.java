package cn.sunline.feignclient;

import cn.sunline.feignclient.model.tfm.repay.RepayApplyReqFeign;
import cn.sunline.feignclient.model.tfm.repay.RepayApplyRespFeign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfm.TFMRepayPlansReqFeign;
import cn.sunline.feignclient.model.tfm.TFMRepayPlansRespFeign;

/**
 * 还款锁分期
 */
@FeignClient(name = "loancore")
public interface TfmRepayPlansClient {

    @Deprecated
    @ResponseBody
    @RequestMapping(value = "/loancore/tfmRepayPlans", method = RequestMethod.POST)
    TFMRepayPlansRespFeign tfmRepayPlans(@RequestBody TFMRepayPlansReqFeign req);

    /**
     * 还款锁分期new
     *
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/loancore/repay/apply", method = RequestMethod.POST)
    RepayApplyRespFeign repayApply(@RequestBody RepayApplyReqFeign req);
}
