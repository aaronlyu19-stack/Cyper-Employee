package cn.caijiajia.channelcore.integration.http.feign.repayengine;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;


@FeignClient(name = "repayengine", path = "/repayengine")
public interface RepayengineFeignClient {

    @RequestMapping(value = "/repay_trial/v2.0.0", method = RequestMethod.POST)
    public RepayTrialResp repayTrial(RepayTrialReq req);

    @RequestMapping(value = "/repay/apply_submit", method = RequestMethod.POST)
    public RepayApplySubmitResp repayApply(RepayApplySubmitReq req);

    @RequestMapping(value = "/repay/apply_result", method = RequestMethod.GET)
    public RepayApplyResultResp queryApplyResult(@RequestParam Map<String,String> params);

}
