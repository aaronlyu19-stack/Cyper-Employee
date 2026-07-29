package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.vipship.common.resp.VIPPayInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * VipshipDelegator
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "vipship", path = "/vipship")
public interface VipshipFeignClient {

    @GetMapping("/vipPayInfo/{orderNo}")
    VIPPayInfoResp getVipPayInfo(@PathVariable("orderNo") String orderNo);
}
