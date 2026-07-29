package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.realrisk.common.req.RealTimeRiskReq;
import cn.caijiajia.realrisk.common.resp.UserBlockResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * RealriskDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "realrisk", path = "/realrisk")
public interface RealriskFeignClient {

    @PostMapping("/realTimeRisk")
    void realTimeRisk(@RequestBody RealTimeRiskReq realTimeRiskReq);

    @GetMapping("/user/{uid}/blockCodes")
    UserBlockResp getUserBlocks(@PathVariable("uid") String uid);
}
