package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * RepayengineDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "repayengine", path = "/repayengine")
public interface RepayengineFeignClient {

    @PostMapping("repay/apply_submit")
    RepayApplySubmitResp repaySubmit(@RequestBody RepayApplySubmitReq req);

    @PostMapping("/repay_trial")
    RepayTrialCalculationResp repayTrial(@RequestBody RepayTrialCalculationReq req);

    @PostMapping("/repay_trial/v2.0.0")
    RepayTrialResp repayTrial(@RequestBody RepayTrialReq repayTrialReq);
}
