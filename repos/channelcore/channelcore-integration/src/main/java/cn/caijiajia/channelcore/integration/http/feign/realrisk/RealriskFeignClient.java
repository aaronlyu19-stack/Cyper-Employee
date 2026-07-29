package cn.caijiajia.channelcore.integration.http.feign.realrisk;

import cn.caijiajia.realrisk.common.req.ValidateBlockReq;
import cn.caijiajia.realrisk.common.resp.CommonResultResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;


@FeignClient(name = "realrisk", path = "/realrisk")
public interface RealriskFeignClient {

    @RequestMapping(value = "/blockCodes/validate", method = RequestMethod.POST)
    public CommonResultResp validateBlockCode(@RequestBody @Valid ValidateBlockReq form);

}
